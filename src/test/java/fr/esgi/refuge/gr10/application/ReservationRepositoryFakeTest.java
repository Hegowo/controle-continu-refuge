package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.fixtures.ReservationBuilder.aReservation;
import static org.assertj.core.api.Assertions.assertThat;

class ReservationRepositoryFakeTest {

    private final ReservationRepositoryFake repository = new ReservationRepositoryFake();

    @Test
    void emptyRepositoryStartsNumberingAtOne() {
        assertThat(repository.prochainNumero()).isEqualTo(1);
    }

    @Test
    void nextNumberFollowsTheHighestStoredNumber() {
        repository.enregistrer(aReservation().numbered(1).build());
        repository.enregistrer(aReservation().numbered(2).build());

        assertThat(repository.prochainNumero()).isEqualTo(3);
    }

    @Test
    void reservationsAreListedInOrderOfFirstRequest() {
        Reservation first = aReservation().numbered(1).build();
        Reservation second = aReservation().numbered(2).build();
        repository.enregistrer(first);
        repository.enregistrer(second);

        repository.enregistrer(first);

        assertThat(repository.toutes()).containsExactly(first, second);
    }

    @Test
    void savingAReservationWithAnExistingNumberReplacesIt() {
        Reservation original = aReservation().numbered(1).build();
        Reservation replacement = aReservation().numbered(1).build();
        repository.enregistrer(original);

        repository.enregistrer(replacement);

        assertThat(repository.toutes()).containsExactly(replacement);
    }
}
