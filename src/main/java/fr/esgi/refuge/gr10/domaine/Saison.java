package fr.esgi.refuge.gr10.domaine;

import java.time.LocalDate;
import java.time.MonthDay;

/** Le refuge est gardé pour les nuits du 15 juin au 14 septembre inclus. */
public final class Saison {
    static final MonthDay PREMIERE_NUIT = MonthDay.of(6, 15);
    static final MonthDay DERNIERE_NUIT = MonthDay.of(9, 14);

    private Saison() {
    }

    public static boolean contient(LocalDate nuit) {
        MonthDay jour = MonthDay.from(nuit);
        return !jour.isBefore(PREMIERE_NUIT) && !jour.isAfter(DERNIERE_NUIT);
    }
}
