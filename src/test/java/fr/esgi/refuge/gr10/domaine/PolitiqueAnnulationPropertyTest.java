package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Random;

import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_20;
import static org.assertj.core.api.Assertions.assertThat;

class PolitiqueAnnulationPropertyTest {

    private static final LocalDate ARRIVAL = JULY_20;
    private static final int CASES = 1_000;
    private static final int MAX_PRICE = 500_000;
    private static final int MAX_DAYS_BEFORE_ARRIVAL = 30;

    @Test
    void refundIsNeverNegativeNorAboveThePrice() {
        Random random = new Random(42);
        for (int i = 0; i < CASES; i++) {
            int price = random.nextInt(MAX_PRICE + 1);
            int daysBeforeArrival = random.nextInt(MAX_DAYS_BEFORE_ARRIVAL + 1);

            int refund = refund(price, daysBeforeArrival);

            assertThat(refund)
                    .as("refund of a price of %d cents, %d days before arrival", price, daysBeforeArrival)
                    .isBetween(0, price);
        }
    }

    @Test
    void cancellingEarlierNeverRefundsLess() {
        Random random = new Random(42);
        for (int i = 0; i < CASES; i++) {
            int price = random.nextInt(MAX_PRICE + 1);
            int daysBeforeArrival = random.nextInt(MAX_DAYS_BEFORE_ARRIVAL);

            int refund = refund(price, daysBeforeArrival);
            int refundOneDayEarlier = refund(price, daysBeforeArrival + 1);

            assertThat(refundOneDayEarlier)
                    .as("refund of a price of %d cents, %d days before arrival compared to %d days",
                            price, daysBeforeArrival + 1, daysBeforeArrival)
                    .isGreaterThanOrEqualTo(refund);
        }
    }

    private static int refund(int price, int daysBeforeArrival) {
        return PolitiqueAnnulation.remboursement(price, ARRIVAL.minusDays(daysBeforeArrival), ARRIVAL);
    }
}
