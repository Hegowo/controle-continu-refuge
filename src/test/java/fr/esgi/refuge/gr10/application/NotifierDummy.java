package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Reservation;

class NotifierDummy implements Notifier {

    @Override
    public void confirmationDepuisListeAttente(Reservation reservation) {
        throw new AssertionError("no notification was expected, but one was sent for " + reservation);
    }
}
