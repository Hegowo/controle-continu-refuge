package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.Leads.BRUNO;
import static fr.esgi.refuge.gr10.fixtures.Leads.CHLOE;
import static fr.esgi.refuge.gr10.fixtures.Leads.DAVID;
import static fr.esgi.refuge.gr10.fixtures.ReservationAssert.assertThatReservation;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_10;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_11;
import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceWaitingListTest {

    private NotifierSpy notifier;
    private RefugeScenario refuge;
    private RefugeService service;

    @BeforeEach
    void setUp() {
        notifier = new NotifierSpy();
        refuge = aRefuge().notifying(notifier);
        service = refuge.service();
    }

    @Test
    void waitingReservationThatFitsInFreedBedsIsConfirmed() {
        Reservation confirmed = refuge.request(ALICE, 30);
        Reservation waiting = refuge.request(BRUNO, 10);
        service.attribuer();

        service.annuler(confirmed);

        assertThatReservation(waiting).isConfirmed();
    }

    @Test
    void leadOfReservationConfirmedFromWaitingListIsNotified() {
        Reservation confirmed = refuge.request(ALICE, 30);
        refuge.request(BRUNO, 10);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).containsExactly(BRUNO);
    }

    @Test
    void waitingGroupTooLargeForFreedBedsStaysWaiting() {
        Reservation tenBeds = refuge.request(ALICE, 10);
        refuge.request(BRUNO, 20);
        Reservation tooLarge = refuge.request(CHLOE, 25);
        service.attribuer();

        service.annuler(tenBeds);

        assertThatReservation(tooLarge).isWaiting();
        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void smallGroupIsConfirmedEvenBehindALargerWaitingGroup() {
        Reservation tenBeds = refuge.request(ALICE, 10);
        refuge.request(BRUNO, 20);
        Reservation tooLarge = refuge.request(CHLOE, 25);
        Reservation small = refuge.request(DAVID, 10);
        service.attribuer();

        service.annuler(tenBeds);

        assertThatReservation(tooLarge).isWaiting();
        assertThatReservation(small).isConfirmed();
        assertThat(notifier.notifiedEmails()).containsExactly(DAVID);
    }

    @Test
    void everyWaitingReservationThatFitsIsConfirmedInRankOrder() {
        Reservation confirmed = refuge.request(ALICE, 30);
        Reservation first = refuge.request(BRUNO, 10);
        Reservation second = refuge.request(CHLOE, 15);
        service.attribuer();

        service.annuler(confirmed);

        assertThatReservation(first).isConfirmed();
        assertThatReservation(second).isConfirmed();
        assertThat(notifier.notifiedEmails()).containsExactly(BRUNO, CHLOE);
    }

    @Test
    void waitingListIsServedInOrderUntilBedsRunOut() {
        Reservation confirmed = refuge.request(ALICE, 30);
        Reservation first = refuge.request(BRUNO, 20);
        Reservation second = refuge.request(CHLOE, 20);
        service.attribuer();

        service.annuler(confirmed);

        assertThatReservation(first).isConfirmed();
        assertThatReservation(second).isWaiting();
    }

    @Test
    void waitingReservationWithANightStillFullIsNotConfirmed() {
        Reservation onJuly10 = refuge.request(ALICE, 30, JULY_10, 1);
        refuge.request(BRUNO, 30, JULY_11, 1);
        Reservation twoNights = refuge.request(CHLOE, 5, JULY_10, 2);
        service.attribuer();

        service.annuler(onJuly10);

        assertThatReservation(twoNights).isWaiting();
    }

    @Test
    void refugeNeverHostsMoreThanThirtyPeopleAfterAWithdrawal() {
        Reservation tenBeds = refuge.request(ALICE, 10);
        refuge.request(BRUNO, 20);
        refuge.request(CHLOE, 25);
        service.attribuer();

        service.annuler(tenBeds);

        assertThat(refuge.peopleHostedOn(JULY_10)).isLessThanOrEqualTo(30);
    }

    @Test
    void cancellingAWaitingReservationConfirmsNobody() {
        refuge.request(ALICE, 30);
        Reservation first = refuge.request(BRUNO, 5);
        Reservation second = refuge.request(CHLOE, 5);
        service.attribuer();

        service.annuler(first);

        assertThatReservation(second).isWaiting();
        assertThat(notifier.notifiedEmails()).isEmpty();
    }
}
