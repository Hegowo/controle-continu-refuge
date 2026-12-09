package fr.esgi.refuge.gr10.domaine;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RandonneurTest {

    @Test
    void negativeAgeIsRejected() {
        assertThatThrownBy(() -> new Randonneur(-1, false))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("-1");
    }

    @Test
    void ageOfZeroIsAccepted() {
        Randonneur newborn = new Randonneur(0, false);

        assertThat(newborn.age()).isZero();
    }
}
