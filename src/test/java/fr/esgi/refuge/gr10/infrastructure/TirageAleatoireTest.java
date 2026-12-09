package fr.esgi.refuge.gr10.infrastructure;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class TirageAleatoireTest {

    private static final long SEED = 2026L;

    @Test
    void sameSeedAlwaysGivesTheSameOrder() {
        List<Reservation> requests = requests(10);

        List<Reservation> firstDraw = new TirageAleatoire(new Random(SEED)).ordonner(requests);
        List<Reservation> secondDraw = new TirageAleatoire(new Random(SEED)).ordonner(requests);

        assertThat(secondDraw).containsExactlyElementsOf(firstDraw);
    }

    @Test
    void drawKeepsEveryRequestExactlyOnce() {
        List<Reservation> requests = requests(10);

        List<Reservation> draw = new TirageAleatoire(new Random(SEED)).ordonner(requests);

        assertThat(draw).containsExactlyInAnyOrderElementsOf(requests);
    }

    @Test
    void drawLeavesTheOriginalListUntouched() {
        List<Reservation> requests = requests(10);
        List<Reservation> requestsBeforeDraw = List.copyOf(requests);

        new TirageAleatoire(new Random(SEED)).ordonner(requests);

        assertThat(requests).containsExactlyElementsOf(requestsBeforeDraw);
    }

    @Test
    void drawShufflesTheRequests() {
        List<Reservation> requests = requests(10);

        List<Reservation> draw = new TirageAleatoire(new Random(SEED)).ordonner(requests);

        assertThat(draw).isNotEqualTo(requests);
    }

    private static List<Reservation> requests(int count) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(number -> new Reservation(number, "hiker" + number + "@refuge.fr",
                        List.of(new Randonneur(35, false)), LocalDate.of(2026, 7, 10), 1))
                .toList();
    }
}
