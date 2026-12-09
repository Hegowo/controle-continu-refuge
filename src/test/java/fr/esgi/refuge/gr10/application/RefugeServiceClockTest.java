package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_12;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_20;
import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceClockTest {

    private static final LocalDate ARRIVAL = JULY_20;
    private static final int PRICE_OF_ONE_ADULT_ONE_NIGHT = 2_500;

    @Test
    void cancellingOnJuly12RefundsEverything() {
        assertThat(refundWhenCancellingOn(JULY_12)).isEqualTo(PRICE_OF_ONE_ADULT_ONE_NIGHT);
    }

    @Test
    void cancellingSevenDaysBeforeArrivalRefundsEverything() {
        assertThat(refundWhenCancellingOn(ARRIVAL.minusDays(7))).isEqualTo(PRICE_OF_ONE_ADULT_ONE_NIGHT);
    }

    @Test
    void cancellingSixDaysBeforeArrivalRefundsHalf() {
        assertThat(refundWhenCancellingOn(ARRIVAL.minusDays(6))).isEqualTo(1_250);
    }

    @Test
    void cancellingTwoDaysBeforeArrivalRefundsHalf() {
        assertThat(refundWhenCancellingOn(ARRIVAL.minusDays(2))).isEqualTo(1_250);
    }

    @Test
    void cancellingTheDayBeforeArrivalRefundsNothing() {
        assertThat(refundWhenCancellingOn(ARRIVAL.minusDays(1))).isZero();
    }

    @Test
    void cancellingOnArrivalDayRefundsNothing() {
        assertThat(refundWhenCancellingOn(ARRIVAL)).isZero();
    }

    @Test
    void daysAreCountedInTheTimeZoneOfTheClock() {
        Instant lateEveningOfJuly13InUtc = Instant.parse("2026-07-13T22:30:00Z");
        Clock parisClockAlreadyOnJuly14 = Clock.fixed(lateEveningOfJuly13InUtc, ZoneId.of("Europe/Paris"));

        int refund = refundWith(aRefuge().runningOn(parisClockAlreadyOnJuly14));

        assertThat(refund).isEqualTo(1_250);
    }

    private static int refundWhenCancellingOn(LocalDate today) {
        return refundWith(aRefuge().openOn(today));
    }

    private static int refundWith(RefugeScenario refuge) {
        Reservation reservation = refuge.request(ALICE, 1, ARRIVAL, 1);
        refuge.service().attribuer();
        return refuge.service().annuler(reservation);
    }
}
