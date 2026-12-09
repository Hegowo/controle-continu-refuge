package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JUNE_14;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JUNE_15;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.SEPTEMBER_14;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.SEPTEMBER_15;
import static org.assertj.core.api.Assertions.assertThat;

class SaisonTest {

    @Test
    void nightOfJune14IsOutOfSeason() {
        assertThat(Saison.contient(JUNE_14)).isFalse();
    }

    @Test
    void nightOfJune15OpensTheSeason() {
        assertThat(Saison.contient(JUNE_15)).isTrue();
    }

    @Test
    void midsummerNightIsInSeason() {
        assertThat(Saison.contient(LocalDate.of(2026, 7, 31))).isTrue();
    }

    @Test
    void nightOfSeptember14ClosesTheSeason() {
        assertThat(Saison.contient(SEPTEMBER_14)).isTrue();
    }

    @Test
    void nightOfSeptember15IsOutOfSeason() {
        assertThat(Saison.contient(SEPTEMBER_15)).isFalse();
    }

    @Test
    void winterNightIsOutOfSeason() {
        assertThat(Saison.contient(LocalDate.of(2026, 1, 10))).isFalse();
    }

    @Test
    void seasonComesBackEveryYear() {
        assertThat(Saison.contient(JUNE_15.plusYears(5))).isTrue();
    }
}
