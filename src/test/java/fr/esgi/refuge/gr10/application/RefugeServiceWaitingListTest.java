package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Planning;
import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceWaitingListTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final LocalDate JULY_10 = LocalDate.of(2026, 7, 10);
    private static final LocalDate JULY_11 = LocalDate.of(2026, 7, 11);

    private ReservationRepositoryFake repository;
    private NotifierSpy notifier;
    private RefugeService service;

    @BeforeEach
    void setUp() {
        repository = new ReservationRepositoryFake();
        notifier = new NotifierSpy();
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new RefugeService(repository, new TirageStub(), notifier, clock);
    }

    @Test
    void waitingReservationThatFitsInFreedBedsIsConfirmed() {
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation waiting = service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(waiting.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void leadOfReservationConfirmedFromWaitingListIsNotified() {
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).containsExactly("bruno@refuge.fr");
    }

    @Test
    void waitingGroupTooLargeForFreedBedsStaysWaiting() {
        Reservation tenBeds = service.demander("alice@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation tooLarge = service.demander("chloe@refuge.fr", groupOf(25), JULY_10, 1);
        service.attribuer();

        service.annuler(tenBeds);

        assertThat(tooLarge.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void smallGroupIsConfirmedEvenBehindALargerWaitingGroup() {
        Reservation tenBeds = service.demander("alice@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation tooLarge = service.demander("chloe@refuge.fr", groupOf(25), JULY_10, 1);
        Reservation small = service.demander("david@refuge.fr", groupOf(10), JULY_10, 1);
        service.attribuer();

        service.annuler(tenBeds);

        assertThat(tooLarge.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(small.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(notifier.notifiedEmails()).containsExactly("david@refuge.fr");
    }

    @Test
    void everyWaitingReservationThatFitsIsConfirmedInRankOrder() {
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation first = service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        Reservation second = service.demander("chloe@refuge.fr", groupOf(15), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(first.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(second.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(notifier.notifiedEmails()).containsExactly("bruno@refuge.fr", "chloe@refuge.fr");
    }

    @Test
    void waitingListIsServedInOrderUntilBedsRunOut() {
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation first = service.demander("bruno@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation second = service.demander("chloe@refuge.fr", groupOf(20), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(first.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(second.statut()).isEqualTo(Statut.EN_ATTENTE);
    }

    @Test
    void waitingReservationWithANightStillFullIsNotConfirmed() {
        Reservation onJuly10 = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(30), JULY_11, 1);
        Reservation twoNights = service.demander("chloe@refuge.fr", groupOf(5), JULY_10, 2);
        service.attribuer();

        service.annuler(onJuly10);

        assertThat(twoNights.statut()).isEqualTo(Statut.EN_ATTENTE);
    }

    @Test
    void refugeNeverHostsMoreThanThirtyPeopleAfterAWithdrawal() {
        Reservation tenBeds = service.demander("alice@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(20), JULY_10, 1);
        service.demander("chloe@refuge.fr", groupOf(25), JULY_10, 1);
        service.attribuer();

        service.annuler(tenBeds);

        assertThat(freeBedsOn(JULY_10)).isGreaterThanOrEqualTo(0);
    }

    @Test
    void cancellingAWaitingReservationConfirmsNobody() {
        service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation first = service.demander("bruno@refuge.fr", groupOf(5), JULY_10, 1);
        Reservation second = service.demander("chloe@refuge.fr", groupOf(5), JULY_10, 1);
        service.attribuer();

        service.annuler(first);

        assertThat(second.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    private int freeBedsOn(LocalDate night) {
        List<Reservation> confirmed = repository.toutes().stream()
                .filter(reservation -> reservation.statut() == Statut.CONFIRMEE)
                .toList();
        return new Planning(confirmed).placesLibres(night);
    }

    private static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, new Randonneur(35, false));
    }
}
