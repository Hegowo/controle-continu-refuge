package fr.esgi.refuge.gr10.fixtures;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;

import java.time.LocalDate;
import java.util.List;

public final class ReservationBuilder {

    private int number = 1;
    private String email = Leads.ALICE;
    private List<Randonneur> hikers = Hikers.soloHiker();
    private LocalDate arrival = SeasonDates.JULY_10;
    private int nights = 1;

    private ReservationBuilder() {
    }

    public static ReservationBuilder aReservation() {
        return new ReservationBuilder();
    }

    public ReservationBuilder numbered(int number) {
        this.number = number;
        return this;
    }

    public ReservationBuilder ledBy(String email) {
        this.email = email;
        return this;
    }

    public ReservationBuilder withHikers(List<Randonneur> hikers) {
        this.hikers = hikers;
        return this;
    }

    public ReservationBuilder withHikers(Randonneur... hikers) {
        return withHikers(List.of(hikers));
    }

    public ReservationBuilder arrivingOn(LocalDate arrival) {
        this.arrival = arrival;
        return this;
    }

    public ReservationBuilder forNights(int nights) {
        this.nights = nights;
        return this;
    }

    public Reservation build() {
        return new Reservation(number, email, hikers, arrival, nights);
    }
}
