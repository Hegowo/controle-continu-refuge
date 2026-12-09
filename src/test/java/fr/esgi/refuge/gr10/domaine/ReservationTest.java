package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static fr.esgi.refuge.gr10.fixtures.Hikers.adult;
import static fr.esgi.refuge.gr10.fixtures.Hikers.adultMember;
import static fr.esgi.refuge.gr10.fixtures.Hikers.alpineClubOf;
import static fr.esgi.refuge.gr10.fixtures.Hikers.child;
import static fr.esgi.refuge.gr10.fixtures.Hikers.childMember;
import static fr.esgi.refuge.gr10.fixtures.Hikers.family;
import static fr.esgi.refuge.gr10.fixtures.Hikers.groupOf;
import static fr.esgi.refuge.gr10.fixtures.ReservationBuilder.aReservation;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_10;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_11;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_12;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JUNE_14;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JUNE_15;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.SEPTEMBER_14;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationTest {

    @Test
    void priceForOneNightIsTheSumOfEachHikerRate() {
        Reservation reservation = aReservation().withHikers(adult(), adultMember(), child(), childMember()).build();

        assertThat(reservation.prix()).isEqualTo(2_500 + 1_750 + 1_250 + 875);
    }

    @Test
    void priceIsMultipliedByTheNumberOfNights() {
        Reservation reservation = aReservation().withHikers(adult(), child()).forNights(3).build();

        assertThat(reservation.prix()).isEqualTo((2_500 + 1_250) * 3);
    }

    @Test
    void familyOfTwoAdultsAndTwoChildrenPays7500CentsPerNight() {
        Reservation reservation = aReservation().withHikers(family()).forNights(2).build();

        assertThat(reservation.prix()).isEqualTo(7_500 * 2);
    }

    @Test
    void alpineClubGetsTheMemberDiscountForEveryHiker() {
        Reservation reservation = aReservation().withHikers(alpineClubOf(4)).build();

        assertThat(reservation.prix()).isEqualTo(1_750 * 4);
    }

    @Test
    void stayOccupiesArrivalNightAndTheFollowingOnes() {
        Reservation reservation = aReservation().arrivingOn(JULY_10).forNights(3).build();

        assertThat(reservation.nuitsOccupees()).containsExactly(JULY_10, JULY_11, JULY_12);
    }

    @Test
    void arrivalOnJune14IsRejected() {
        assertThatThrownBy(() -> aReservation().arrivingOn(JUNE_14).build())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void arrivalOnJune15IsAccepted() {
        Reservation reservation = aReservation().arrivingOn(JUNE_15).build();

        assertThat(reservation.nuitsOccupees()).containsExactly(JUNE_15);
    }

    @Test
    void arrivalOnSeptember14ForOneNightIsAccepted() {
        Reservation reservation = aReservation().arrivingOn(SEPTEMBER_14).forNights(1).build();

        assertThat(reservation.nuitsOccupees()).containsExactly(SEPTEMBER_14);
    }

    @Test
    void arrivalOnSeptember14ForTwoNightsIsRejected() {
        assertThatThrownBy(() -> aReservation().arrivingOn(SEPTEMBER_14).forNights(2).build())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void stayStartingBeforeTheSeasonIsRejected() {
        assertThatThrownBy(() -> aReservation().arrivingOn(JUNE_14).forNights(3).build())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reservationWithoutEmailIsRejected() {
        assertThatThrownBy(() -> aReservation().ledBy(null).build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    void reservationWithBlankEmailIsRejected() {
        assertThatThrownBy(() -> aReservation().ledBy("   ").build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("email");
    }

    @Test
    void reservationWithoutHikerIsRejected() {
        assertThatThrownBy(() -> aReservation().withHikers(List.of()).build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("randonneurs");
    }

    @Test
    void reservationForThirtyHikersIsAccepted() {
        Reservation reservation = aReservation().withHikers(groupOf(30)).build();

        assertThat(reservation.personnes()).isEqualTo(30);
    }

    @Test
    void reservationForThirtyOneHikersIsRejected() {
        assertThatThrownBy(() -> aReservation().withHikers(groupOf(31)).build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("randonneurs");
    }

    @Test
    void reservationForZeroNightIsRejected() {
        assertThatThrownBy(() -> aReservation().forNights(0).build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nuits");
    }

    @Test
    void reservationForThreeNightsIsAccepted() {
        Reservation reservation = aReservation().forNights(3).build();

        assertThat(reservation.nuits()).isEqualTo(3);
    }

    @Test
    void reservationForFourNightsIsRejected() {
        assertThatThrownBy(() -> aReservation().forNights(4).build())
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nuits");
    }
}
