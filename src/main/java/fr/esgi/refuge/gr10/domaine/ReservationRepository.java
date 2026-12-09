package fr.esgi.refuge.gr10.domaine;

import java.util.List;

public interface ReservationRepository {
    int prochainNumero();

    /** Ajoute la réservation, ou remplace celle qui porte le même numéro. */
    void enregistrer(Reservation reservation);

    /** Toutes les réservations, dans l'ordre de leur première demande. */
    List<Reservation> toutes();
}
