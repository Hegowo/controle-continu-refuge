package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceClockTest {

    private static final LocalDate ARRIVAL = LocalDate.of(2026, 7, 20);
    private static final int PRICE_OF_ONE_ADULT_ONE_NIGHT = 2_500;

    @Test
    void cancellingOnJuly12RefundsEverything() {
        assertThat(refundWhenCancellingOn(LocalDate.of(2026, 7, 12))).isEqualTo(PRICE_OF_ONE_ADULT_ONE_NIGHT);
    }

    @Test
    void cancellingOnJuly13SevenDaysBeforeArrivalRefundsEverything() {
        assertThat(refundWhenCancellingOn(LocalDate.of(2026, 7, 13))).isEqualTo(PRICE_OF_ONE_ADULT_ONE_NIGHT);
    }

    @Test
    void cancellingOnJuly14SixDaysBeforeArrivalRefundsHalf() {
        assertThat(refundWhenCancellingOn(LocalDate.of(2026, 7, 14))).isEqualTo(1_250);
    }

    @Test
    void cancellingOnJuly18TwoDaysBeforeArrivalRefundsHalf() {
        assertThat(refundWhenCancellingOn(LocalDate.of(2026, 7, 18))).isEqualTo(1_250);
    }

    @Test
    void cancellingOnJuly19TheDayBeforeArrivalRefundsNothing() {
        assertThat(refundWhenCancellingOn(LocalDate.of(2026, 7, 19))).isZero();
    }

    @Test
    void cancellingOnArrivalDayRefundsNothing() {
        assertThat(refundWhenCancellingOn(ARRIVAL)).isZero();
    }

    @Test
    void daysAreCountedInTheTimeZoneOfTheClock() {
        Instant lateEveningInParis = Instant.parse("2026-07-13T22:30:00Z");
        Clock parisClock = Clock.fixed(lateEveningInParis, ZoneId.of("Europe/Paris"));

        int refund = refundWith(parisClock);

        assertThat(refund).isEqualTo(1_250);
    }

    private static int refundWhenCancellingOn(LocalDate today) {
        return refundWith(Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
    }

    private static int refundWith(Clock clock) {
        RefugeService service = new RefugeService(new ReservationRepositoryFake(), new TirageStub(), new NotifierDummy(), clock);
        Reservation reservation = service.demander("alice@refuge.fr", List.of(new Randonneur(35, false)), ARRIVAL, 1);
        service.attribuer();
        return service.annuler(reservation);
    }
}
