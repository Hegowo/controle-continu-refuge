package fr.esgi.refuge.gr10.infrastructure;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Tirage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Tirage au sort : mélange les demandes. */
public class TirageAleatoire implements Tirage {
    private final Random hasard;

    public TirageAleatoire(Random hasard) {
        this.hasard = hasard;
    }

    @Override
    public List<Reservation> ordonner(List<Reservation> demandes) {
        List<Reservation> ordre = new ArrayList<>(demandes);
        Collections.shuffle(ordre, hasard);
        return ordre;
    }
}
