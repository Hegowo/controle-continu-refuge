package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import fr.esgi.refuge.gr10.domaine.Tirage;
import fr.esgi.refuge.gr10.fixtures.Clocks;
import fr.esgi.refuge.gr10.fixtures.Hikers;
import fr.esgi.refuge.gr10.fixtures.SeasonDates;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

final class RefugeScenario {

    private final ReservationRepositoryFake repository = new ReservationRepositoryFake();
    private Tirage draw = new TirageStub();
    private Notifier notifier = new NotifierDummy();
    private Clock clock = Clocks.fixedOn(SeasonDates.TODAY);
    private RefugeService service;

    private RefugeScenario() {
    }

    static RefugeScenario aRefuge() {
        return new RefugeScenario();
    }

    RefugeScenario drawing(String... drawnEmails) {
        return drawingWith(new TirageStub(drawnEmails));
    }

    RefugeScenario drawingWith(Tirage draw) {
        this.draw = draw;
        return this;
    }

    RefugeScenario notifying(Notifier notifier) {
        this.notifier = notifier;
        return this;
    }

    RefugeScenario openOn(LocalDate today) {
        return runningOn(Clocks.fixedOn(today));
    }

    RefugeScenario runningOn(Clock clock) {
        this.clock = clock;
        return this;
    }

    RefugeService service() {
        if (service == null) {
            service = new RefugeService(repository, draw, notifier, clock);
        }
        return service;
    }

    Reservation request(String email, int groupSize) {
        return request(email, groupSize, SeasonDates.JULY_10, 1);
    }

    Reservation request(String email, int groupSize, LocalDate arrival, int nights) {
        return service().demander(email, Hikers.groupOf(groupSize), arrival, nights);
    }

    List<Reservation> reservations() {
        return repository.toutes();
    }

    int peopleHostedOn(LocalDate night) {
        return reservations().stream()
                .filter(reservation -> reservation.statut() == Statut.CONFIRMEE)
                .filter(reservation -> reservation.nuitsOccupees().contains(night))
                .mapToInt(Reservation::personnes)
                .sum();
    }
}
