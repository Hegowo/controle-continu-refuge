package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.fixtures.Hikers.adult;
import static fr.esgi.refuge.gr10.fixtures.Hikers.adultMember;
import static fr.esgi.refuge.gr10.fixtures.Hikers.aged;
import static fr.esgi.refuge.gr10.fixtures.Hikers.child;
import static fr.esgi.refuge.gr10.fixtures.Hikers.childMember;
import static fr.esgi.refuge.gr10.fixtures.Hikers.memberAged;
import static org.assertj.core.api.Assertions.assertThat;

class TarifTest {

    @Test
    void adultPaysFullNightlyRate() {
        assertThat(Tarif.nuitee(adult())).isEqualTo(2_500);
    }

    @Test
    void childPaysHalfTheNightlyRate() {
        assertThat(Tarif.nuitee(child())).isEqualTo(1_250);
    }

    @Test
    void adultClubMemberGetsThirtyPercentDiscount() {
        assertThat(Tarif.nuitee(adultMember())).isEqualTo(1_750);
    }

    @Test
    void memberDiscountStacksWithChildRate() {
        assertThat(Tarif.nuitee(childMember())).isEqualTo(875);
    }

    @Test
    void elevenYearOldStillPaysChildRate() {
        assertThat(Tarif.nuitee(aged(11))).isEqualTo(1_250);
    }

    @Test
    void twelveYearOldPaysAdultRate() {
        assertThat(Tarif.nuitee(aged(12))).isEqualTo(2_500);
    }

    @Test
    void twelveYearOldMemberGetsDiscountOnAdultRate() {
        assertThat(Tarif.nuitee(memberAged(12))).isEqualTo(1_750);
    }

    @Test
    void newbornPaysChildRate() {
        assertThat(Tarif.nuitee(aged(0))).isEqualTo(1_250);
    }
}
