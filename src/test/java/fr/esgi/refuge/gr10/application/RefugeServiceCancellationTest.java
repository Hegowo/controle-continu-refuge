package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.Leads.BRUNO;
import static fr.esgi.refuge.gr10.fixtures.ReservationAssert.assertThatReservation;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RefugeServiceCancellationTest {

    private static final int PRICE_OF_TWO_ADULTS_ONE_NIGHT = 5_000;

    private RefugeScenario refuge;
    private RefugeService service;

    @BeforeEach
    void setUp() {
        refuge = aRefuge().openOn(TODAY);
        service = refuge.service();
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

        assertThatReservation(confirmed).isCancelled();
    }

    @Test
    void cancellingARequestNotYetAllocatedRefundsNothing() {
        Reservation requested = refuge.request(ALICE, 2);

        int refund = service.annuler(requested);

        assertThat(refund).isZero();
        assertThatReservation(requested).isCancelled();
    }

    @Test
    void cancellingAWaitingReservationRefundsNothing() {
        refuge.request(ALICE, 30);
        Reservation waiting = refuge.request(BRUNO, 2);
        service.attribuer();

        int refund = service.annuler(waiting);

        assertThat(refund).isZero();
        assertThatReservation(waiting).isCancelled();
    }

    @Test
    void cancellingAnAlreadyCancelledReservationIsRejected() {
        Reservation cancelled = confirmedReservationArrivingIn(10);
        service.annuler(cancelled);

        assertThatThrownBy(() -> service.annuler(cancelled))
                .isExactlyInstanceOf(IllegalStateException.class);
        assertThatReservation(cancelled).isCancelled();
    }

    private Reservation confirmedReservationArrivingIn(int daysBeforeArrival) {
        LocalDate arrival = TODAY.plusDays(daysBeforeArrival);
        Reservation reservation = refuge.request(ALICE, 2, arrival, 1);
        service.attribuer();
        return reservation;
    }
}
