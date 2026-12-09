package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import fr.esgi.refuge.gr10.infrastructure.TirageAleatoire;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeCapacityPropertyTest {

    private static final int SCENARIOS = 500;
    private static final int CAPACITY = 30;
    private static final int MAX_REQUESTS = 12;
    private static final int MAX_NIGHTS = 3;
    private static final int ARRIVAL_WINDOW_IN_DAYS = 5;
    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final LocalDate FIRST_ARRIVAL = LocalDate.of(2026, 7, 10);

    @Test
    void noNightEverHostsMoreThanThirtyPeopleWhateverTheRequestsAndCancellations() {
        for (long seed = 0; seed < SCENARIOS; seed++) {
            Random random = new Random(seed);
            ReservationRepositoryFake repository = new ReservationRepositoryFake();
            RefugeService service = new RefugeService(repository, new TirageAleatoire(random), new NotifierSpy(), clockAt(TODAY));
            List<Reservation> requests = randomRequests(service, random);

            service.attribuer();
            assertNoNightIsOverbooked(repository, seed, "after allocation");

            for (Reservation request : requests) {
                if (random.nextBoolean()) {
                    service.annuler(request);
                    assertNoNightIsOverbooked(repository, seed, "after cancelling reservation " + request.numero());
                }
            }
        }
    }

    private static List<Reservation> randomRequests(RefugeService service, Random random) {
        List<Reservation> requests = new ArrayList<>();
        int count = 1 + random.nextInt(MAX_REQUESTS);
        for (int i = 0; i < count; i++) {
            List<Randonneur> group = Collections.nCopies(1 + random.nextInt(CAPACITY), new Randonneur(35, false));
            LocalDate arrival = FIRST_ARRIVAL.plusDays(random.nextInt(ARRIVAL_WINDOW_IN_DAYS));
            int nights = 1 + random.nextInt(MAX_NIGHTS);
            requests.add(service.demander("hiker" + i + "@refuge.fr", group, arrival, nights));
        }
        return requests;
    }

    private static void assertNoNightIsOverbooked(ReservationRepositoryFake repository, long seed, String step) {
        List<Reservation> reservations = repository.toutes();
        for (int day = 0; day < ARRIVAL_WINDOW_IN_DAYS + MAX_NIGHTS; day++) {
            LocalDate night = FIRST_ARRIVAL.plusDays(day);
            int hosted = reservations.stream()
                    .filter(reservation -> reservation.statut() == Statut.CONFIRMEE)
                    .filter(reservation -> reservation.nuitsOccupees().contains(night))
                    .mapToInt(Reservation::personnes)
                    .sum();

            assertThat(hosted)
                    .as("people hosted on %s %s, scenario seed %d, reservations %s", night, step, seed, reservations)
                    .isLessThanOrEqualTo(CAPACITY);
        }
    }

    private static Clock clockAt(LocalDate date) {
        return Clock.fixed(date.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }
}
