package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.infrastructure.TirageAleatoire;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_10;
import static org.assertj.core.api.Assertions.assertThat;

class RefugeCapacityPropertyTest {

    private static final int SCENARIOS = 500;
    private static final int CAPACITY = 30;
    private static final int MAX_REQUESTS = 12;
    private static final int MAX_NIGHTS = 3;
    private static final int ARRIVAL_WINDOW_IN_DAYS = 5;
    private static final LocalDate FIRST_ARRIVAL = JULY_10;

    @Test
    void noNightEverHostsMoreThanThirtyPeopleWhateverTheRequestsAndCancellations() {
        for (long seed = 0; seed < SCENARIOS; seed++) {
            Random random = new Random(seed);
            RefugeScenario refuge = aRefuge().drawingWith(new TirageAleatoire(random)).notifying(new NotifierSpy());
            List<Reservation> requests = randomRequests(refuge, random);

            refuge.service().attribuer();
            assertNoNightIsOverbooked(refuge, seed, "after allocation");

            for (Reservation request : requests) {
                if (random.nextBoolean()) {
                    refuge.service().annuler(request);
                    assertNoNightIsOverbooked(refuge, seed, "after cancelling reservation " + request.numero());
                }
            }
        }
    }

    private static List<Reservation> randomRequests(RefugeScenario refuge, Random random) {
        List<Reservation> requests = new ArrayList<>();
        int count = 1 + random.nextInt(MAX_REQUESTS);
        for (int i = 0; i < count; i++) {
            int groupSize = 1 + random.nextInt(CAPACITY);
            LocalDate arrival = FIRST_ARRIVAL.plusDays(random.nextInt(ARRIVAL_WINDOW_IN_DAYS));
            int nights = 1 + random.nextInt(MAX_NIGHTS);
            requests.add(refuge.request("hiker" + i + "@refuge.fr", groupSize, arrival, nights));
        }
        return requests;
    }

    private static void assertNoNightIsOverbooked(RefugeScenario refuge, long seed, String step) {
        for (int day = 0; day < ARRIVAL_WINDOW_IN_DAYS + MAX_NIGHTS; day++) {
            LocalDate night = FIRST_ARRIVAL.plusDays(day);

            assertThat(refuge.peopleHostedOn(night))
                    .as("people hosted on %s %s, scenario seed %d, reservations %s", night, step, seed, refuge.reservations())
                    .isLessThanOrEqualTo(CAPACITY);
        }
    }
}
