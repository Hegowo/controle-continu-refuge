package fr.esgi.refuge.gr10.application;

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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefugeServiceCancellationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final int PRICE_OF_TWO_ADULTS_ONE_NIGHT = 5_000;

    private RefugeService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new RefugeService(new ReservationRepositoryFake(), new TirageStub(), new NotifierDummy(), clock);
    }

    @Test
    void cancellingSevenDaysBeforeArrivalRefundsEverything() {
        Reservation confirmed = confirmedReservationArrivingIn(7);

        int refund = service.annuler(confirmed);

        assertThat(refund).isEqualTo(PRICE_OF_TWO_ADULTS_ONE_NIGHT);
    }

    @Test
    void cancellingSixDaysBeforeArrivalRefundsHalf() {
        Reservation confirmed = confirmedReservationArrivingIn(6);

        int refund = service.annuler(confirmed);

        assertThat(refund).isEqualTo(PRICE_OF_TWO_ADULTS_ONE_NIGHT / 2);
    }

    @Test
    void cancellingTwoDaysBeforeArrivalRefundsHalf() {
        Reservation confirmed = confirmedReservationArrivingIn(2);

        int refund = service.annuler(confirmed);

        assertThat(refund).isEqualTo(PRICE_OF_TWO_ADULTS_ONE_NIGHT / 2);
    }

    @Test
    void cancellingOneDayBeforeArrivalRefundsNothing() {
        Reservation confirmed = confirmedReservationArrivingIn(1);

        int refund = service.annuler(confirmed);

        assertThat(refund).isZero();
    }

    @Test
    void cancelledReservationGetsCancelledStatus() {
        Reservation confirmed = confirmedReservationArrivingIn(10);

        service.annuler(confirmed);

        assertThat(confirmed.statut()).isEqualTo(Statut.ANNULEE);
    }

    @Test
    void cancellingARequestNotYetAllocatedRefundsNothing() {
        Reservation requested = service.demander("alice@refuge.fr", groupOf(2), TODAY.plusDays(10), 1);

        int refund = service.annuler(requested);

        assertThat(refund).isZero();
        assertThat(requested.statut()).isEqualTo(Statut.ANNULEE);
    }

    @Test
    void cancellingAWaitingReservationRefundsNothing() {
        LocalDate arrival = TODAY.plusDays(10);
        service.demander("alice@refuge.fr", groupOf(30), arrival, 1);
        Reservation waiting = service.demander("bruno@refuge.fr", groupOf(2), arrival, 1);
        service.attribuer();

        int refund = service.annuler(waiting);

        assertThat(refund).isZero();
        assertThat(waiting.statut()).isEqualTo(Statut.ANNULEE);
    }

    @Test
    void cancellingAnAlreadyCancelledReservationIsRejected() {
        Reservation cancelled = confirmedReservationArrivingIn(10);
        service.annuler(cancelled);

        assertThatThrownBy(() -> service.annuler(cancelled))
                .isExactlyInstanceOf(IllegalStateException.class);
        assertThat(cancelled.statut()).isEqualTo(Statut.ANNULEE);
    }

    private Reservation confirmedReservationArrivingIn(int daysBeforeArrival) {
        Reservation reservation = service.demander("alice@refuge.fr", groupOf(2), TODAY.plusDays(daysBeforeArrival), 1);
        service.attribuer();
        return reservation;
    }

    private static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, new Randonneur(35, false));
    }
}
