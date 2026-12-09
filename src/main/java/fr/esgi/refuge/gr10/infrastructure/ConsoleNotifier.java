package fr.esgi.refuge.gr10.infrastructure;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Reservation;

/** Simulé : affiche le message au lieu d'envoyer un mail. */
public class ConsoleNotifier implements Notifier {
    @Override
    public void confirmationDepuisListeAttente(Reservation reservation) {
        System.out.println("Mail à " + reservation.email() + " : une place s'est libérée, " + reservation + " confirmée");
    }
}
