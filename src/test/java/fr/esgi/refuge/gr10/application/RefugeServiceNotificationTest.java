package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceNotificationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final LocalDate JULY_10 = LocalDate.of(2026, 7, 10);

    @Test
    void onlyTheLeadOfTheReservationConfirmedByAWithdrawalIsNotified() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("chloe@refuge.fr", groupOf(25), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).containsExactly("bruno@refuge.fr");
    }

    @Test
    void leadIsNotNotifiedAgainByALaterAllocation() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.attribuer();
        service.annuler(confirmed);

        service.attribuer();

        assertThat(notifier.notifiedEmails()).containsExactly("bruno@refuge.fr");
    }

    @Test
    void cancellingARequestNotYetAllocatedNotifiesNobody() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.attribuer();
        Reservation requested = service.demander("chloe@refuge.fr", groupOf(5), JULY_10, 1);

        service.annuler(requested);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void cancellingAWaitingReservationNotifiesNobody() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation waiting = service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("chloe@refuge.fr", groupOf(5), JULY_10, 1);
        service.attribuer();

        service.annuler(waiting);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void withdrawalWithAnEmptyWaitingListNotifiesNobody() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void confirmationAtAllocationIsNotAnnouncedAsComingFromTheWaitingList() {
        NotifierSpy notifier = new NotifierSpy();
        RefugeService service = serviceNotifying(notifier);
        service.demander("alice@refuge.fr", groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(notifier.notifiedEmails()).isEmpty();
    }

    @Test
    void everyLeadConfirmedByAWithdrawalIsNotifiedOnceInWaitingOrder() {
        NotifierMock notifier = new NotifierMock();
        notifier.expectNotificationOf("bruno@refuge.fr");
        notifier.expectNotificationOf("chloe@refuge.fr");
        RefugeService service = serviceNotifying(notifier);
        Reservation confirmed = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);
        service.demander("chloe@refuge.fr", groupOf(15), JULY_10, 1);
        service.demander("david@refuge.fr", groupOf(20), JULY_10, 1);
        service.attribuer();

        service.annuler(confirmed);

        notifier.verify();
    }

    private static RefugeService serviceNotifying(Notifier notifier) {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        return new RefugeService(new ReservationRepositoryFake(), new TirageStub(), notifier, clock);
    }

    private static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, new Randonneur(35, false));
    }
}
