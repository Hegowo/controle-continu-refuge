package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TarifTest {

    @Test
    void adultPaysFullNightlyRate() {
        Randonneur adult = new Randonneur(35, false);

        assertThat(Tarif.nuitee(adult)).isEqualTo(2_500);
    }

    @Test
    void childPaysHalfTheNightlyRate() {
        Randonneur child = new Randonneur(8, false);

        assertThat(Tarif.nuitee(child)).isEqualTo(1_250);
    }

    @Test
    void adultClubMemberGetsThirtyPercentDiscount() {
        Randonneur adultMember = new Randonneur(35, true);

        assertThat(Tarif.nuitee(adultMember)).isEqualTo(1_750);
    }

    @Test
    void memberDiscountStacksWithChildRate() {
        Randonneur childMember = new Randonneur(8, true);

        assertThat(Tarif.nuitee(childMember)).isEqualTo(875);
    }

    @Test
    void elevenYearOldStillPaysChildRate() {
        Randonneur elevenYearOld = new Randonneur(11, false);

        assertThat(Tarif.nuitee(elevenYearOld)).isEqualTo(1_250);
    }

    @Test
    void twelveYearOldPaysAdultRate() {
        Randonneur twelveYearOld = new Randonneur(12, false);

        assertThat(Tarif.nuitee(twelveYearOld)).isEqualTo(2_500);
    }

    @Test
    void twelveYearOldMemberGetsDiscountOnAdultRate() {
        Randonneur twelveYearOldMember = new Randonneur(12, true);

        assertThat(Tarif.nuitee(twelveYearOldMember)).isEqualTo(1_750);
    }

    @Test
    void newbornPaysChildRate() {
        Randonneur newborn = new Randonneur(0, false);

        assertThat(Tarif.nuitee(newborn)).isEqualTo(1_250);
    }
}
