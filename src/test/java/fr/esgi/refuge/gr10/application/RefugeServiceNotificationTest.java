package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.Leads.BRUNO;
import static fr.esgi.refuge.gr10.fixtures.Leads.CHLOE;
import static fr.esgi.refuge.gr10.fixtures.Leads.DAVID;
import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceNotificationTest {

    private final NotifierSpy notifier = new NotifierSpy();
    private final RefugeScenario refuge = aRefuge().notifying(notifier);
    private final RefugeService service = refuge.service();

    @Test
    void onlyTheLeadOfTheReservationConfirmedByAWithdrawalIsNotified() {
        Reservation confirmed = refuge.request(ALICE, 30);
        refuge.request(BRUNO, 10);
        refuge.request(CHLOE, 25);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).containsExactly(BRUNO);
    }

    @Test
    void leadIsNotNotifiedAgainByALaterAllocation() {
        Reservation confirmed = refuge.request(ALICE, 30);
        refuge.request(BRUNO, 10);
        service.attribuer();
        service.annuler(confirmed);

        service.attribuer();

        assertThat(notifier.notifiedEmails()).containsExactly(BRUNO);
    }

    @Test
    void cancellingARequestNotYetAllocatedNotifiesNobody() {
        refuge.request(ALICE, 30);
        refuge.request(BRUNO, 10);
        service.attribuer();
        Reservation requested = refuge.request(CHLOE, 5);

        service.annuler(requested);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void cancellingAWaitingReservationNotifiesNobody() {
        refuge.request(ALICE, 30);
        Reservation waiting = refuge.request(BRUNO, 10);
        refuge.request(CHLOE, 5);
        service.attribuer();

        service.annuler(waiting);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void withdrawalWithAnEmptyWaitingListNotifiesNobody() {
        Reservation confirmed = refuge.request(ALICE, 30);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void confirmationAtAllocationIsNotAnnouncedAsComingFromTheWaitingList() {
        refuge.request(ALICE, 10);

        service.attribuer();

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void everyLeadConfirmedByAWithdrawalIsNotifiedOnceInWaitingOrder() {
        NotifierMock mock = new NotifierMock();
        mock.expectNotificationOf(BRUNO);
        mock.expectNotificationOf(CHLOE);
        RefugeScenario refugeWithMock = aRefuge().notifying(mock);
        Reservation confirmed = refugeWithMock.request(ALICE, 30);
        refugeWithMock.request(BRUNO, 10);
        refugeWithMock.request(CHLOE, 15);
        refugeWithMock.request(DAVID, 20);
        refugeWithMock.service().attribuer();

        refugeWithMock.service().annuler(confirmed);

        mock.verify();
    }
}
