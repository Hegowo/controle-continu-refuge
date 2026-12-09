package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationRepositoryFakeTest {

    private final ReservationRepositoryFake repository = new ReservationRepositoryFake();

    @Test
    void emptyRepositoryStartsNumberingAtOne() {
        assertThat(repository.prochainNumero()).isEqualTo(1);
    }

    @Test
    void nextNumberFollowsTheHighestStoredNumber() {
        repository.enregistrer(reservationNumbered(1));
        repository.enregistrer(reservationNumbered(2));

        assertThat(repository.prochainNumero()).isEqualTo(3);
    }

    @Test
    void reservationsAreListedInOrderOfFirstRequest() {
        Reservation first = reservationNumbered(1);
        Reservation second = reservationNumbered(2);
        repository.enregistrer(first);
        repository.enregistrer(second);

        repository.enregistrer(first);

        assertThat(repository.toutes()).containsExactly(first, second);
    }

    @Test
    void savingAReservationWithAnExistingNumberReplacesIt() {
        Reservation original = reservationNumbered(1);
        Reservation replacement = reservationNumbered(1);
        repository.enregistrer(original);

        repository.enregistrer(replacement);

        assertThat(repository.toutes()).containsExactly(replacement);
    }

    private static Reservation reservationNumbered(int number) {
        return new Reservation(number, "alice@refuge.fr", List.of(new Randonneur(35, false)), LocalDate.of(2026, 7, 10), 1);
    }
}
