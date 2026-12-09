package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationTest {

    private static final LocalDate IN_SEASON = LocalDate.of(2026, 7, 10);
    private static final Randonneur ADULT = new Randonneur(35, false);
    private static final Randonneur ADULT_MEMBER = new Randonneur(35, true);
    private static final Randonneur CHILD = new Randonneur(8, false);
    private static final Randonneur CHILD_MEMBER = new Randonneur(8, true);

    @Test
    void priceForOneNightIsTheSumOfEachHikerRate() {
        Reservation reservation = reservation(List.of(ADULT, ADULT_MEMBER, CHILD, CHILD_MEMBER), IN_SEASON, 1);

        assertThat(reservation.prix()).isEqualTo(2_500 + 1_750 + 1_250 + 875);
    }

    @Test
    void priceIsMultipliedByTheNumberOfNights() {
        Reservation reservation = reservation(List.of(ADULT, CHILD), IN_SEASON, 3);

        assertThat(reservation.prix()).isEqualTo((2_500 + 1_250) * 3);
    }

    @Test
    void stayOccupiesArrivalNightAndTheFollowingOnes() {
        Reservation reservation = reservation(List.of(ADULT), LocalDate.of(2026, 7, 10), 3);

        assertThat(reservation.nuitsOccupees()).containsExactly(
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 11),
                LocalDate.of(2026, 7, 12));
    }

    @Test
    void arrivalOnJune14IsRejected() {
        assertThatThrownBy(() -> reservation(List.of(ADULT), LocalDate.of(2026, 6, 14), 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void arrivalOnJune15IsAccepted() {
        Reservation reservation = reservation(List.of(ADULT), LocalDate.of(2026, 6, 15), 1);

        assertThat(reservation.nuitsOccupees()).containsExactly(LocalDate.of(2026, 6, 15));
    }

    @Test
    void arrivalOnSeptember14ForOneNightIsAccepted() {
        Reservation reservation = reservation(List.of(ADULT), LocalDate.of(2026, 9, 14), 1);

        assertThat(reservation.nuitsOccupees()).containsExactly(LocalDate.of(2026, 9, 14));
    }

    @Test
    void arrivalOnSeptember14ForTwoNightsIsRejected() {
        assertThatThrownBy(() -> reservation(List.of(ADULT), LocalDate.of(2026, 9, 14), 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void stayStartingBeforeTheSeasonIsRejected() {
        assertThatThrownBy(() -> reservation(List.of(ADULT), LocalDate.of(2026, 6, 14), 3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Reservation reservation(List<Randonneur> hikers, LocalDate arrival, int nights) {
        return new Reservation(1, "lead@refuge.fr", hikers, arrival, nights);
    }
}
