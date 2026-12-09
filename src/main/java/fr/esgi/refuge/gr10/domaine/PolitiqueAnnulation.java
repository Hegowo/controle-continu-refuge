package fr.esgi.refuge.gr10.domaine;

import java.time.LocalDate;

import static java.time.temporal.ChronoUnit.DAYS;

/** Remboursement d'une réservation confirmée, selon le nombre de jours avant l'arrivée. */
public final class PolitiqueAnnulation {

    private PolitiqueAnnulation() {
    }

    public static int remboursement(int prix, LocalDate aujourdhui, LocalDate arrivee) {
        long jours = DAYS.between(aujourdhui, arrivee);
        if (jours >= 7) {
            return prix;
        }
        if (jours >= 2) {
            return prix / 2;
        }
        return 0;
    }
}
