package fr.esgi.refuge.gr10.domaine;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Occupation du refuge, nuit par nuit, par les réservations confirmées. */
public class Planning {
    public static final int CAPACITE = 30;

    private final Map<LocalDate, Integer> occupation = new HashMap<>();

    public Planning(List<Reservation> confirmees) {
        confirmees.forEach(this::ajouter);
    }

    public int placesLibres(LocalDate nuit) {
        return CAPACITE - occupation.getOrDefault(nuit, 0);
    }

    public boolean peutAccueillir(Reservation reservation) {
        return reservation.nuitsOccupees().stream()
                .allMatch(nuit -> placesLibres(nuit) >= reservation.personnes());
    }

    public void ajouter(Reservation reservation) {
        for (LocalDate nuit : reservation.nuitsOccupees()) {
            occupation.merge(nuit, reservation.personnes(), Integer::sum);
        }
    }
}
