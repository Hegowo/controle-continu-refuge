package fr.esgi.refuge.gr10.domaine;

import java.util.List;

/** Ordonne les demandes avant l'attribution des places. */
public interface Tirage {
    List<Reservation> ordonner(List<Reservation> demandes);
}
