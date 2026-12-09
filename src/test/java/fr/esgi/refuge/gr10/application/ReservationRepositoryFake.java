package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.ReservationRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class ReservationRepositoryFake implements ReservationRepository {

    private final Map<Integer, Reservation> reservationsByNumber = new LinkedHashMap<>();

    @Override
    public int prochainNumero() {
        return reservationsByNumber.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    @Override
    public void enregistrer(Reservation reservation) {
        reservationsByNumber.put(reservation.numero(), reservation);
    }

    @Override
    public List<Reservation> toutes() {
        return List.copyOf(reservationsByNumber.values());
    }
}
