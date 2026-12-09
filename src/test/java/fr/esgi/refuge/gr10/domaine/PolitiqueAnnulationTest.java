package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_20;
import static org.assertj.core.api.Assertions.assertThat;

class PolitiqueAnnulationTest {

    private static final LocalDate ARRIVAL = JULY_20;
    private static final int PRICE = 10_000;

    @Test
    void eightDaysBeforeArrivalEverythingIsRefunded() {
        assertThat(refund(PRICE, 8)).isEqualTo(10_000);
    }

    @Test
    void sevenDaysBeforeArrivalEverythingIsRefunded() {
        assertThat(refund(PRICE, 7)).isEqualTo(10_000);
    }

    @Test
    void sixDaysBeforeArrivalHalfIsRefunded() {
        assertThat(refund(PRICE, 6)).isEqualTo(5_000);
    }

    @Test
    void twoDaysBeforeArrivalHalfIsRefunded() {
        assertThat(refund(PRICE, 2)).isEqualTo(5_000);
    }

    @Test
    void oneDayBeforeArrivalNothingIsRefunded() {
        assertThat(refund(PRICE, 1)).isZero();
    }

    @Test
    void onArrivalDayNothingIsRefunded() {
        assertThat(refund(PRICE, 0)).isZero();
    }

    @Test
    void halfOfAnOddPriceIsRoundedDownToTheCent() {
        assertThat(refund(875, 3)).isEqualTo(437);
    }

    private static int refund(int price, int daysBeforeArrival) {
        return PolitiqueAnnulation.remboursement(price, ARRIVAL.minusDays(daysBeforeArrival), ARRIVAL);
    }
}
