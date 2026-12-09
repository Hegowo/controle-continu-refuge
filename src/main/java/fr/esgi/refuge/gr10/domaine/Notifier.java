package fr.esgi.refuge.gr10.domaine;

public interface Notifier {
    /** Prévient le responsable qu'une place s'est libérée et que sa réservation est confirmée. */
    void confirmationDepuisListeAttente(Reservation reservation);
}
