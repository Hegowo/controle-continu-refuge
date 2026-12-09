package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Reservation;

import java.util.ArrayList;
import java.util.List;

class NotifierSpy implements Notifier {

    private final List<String> notifiedEmails = new ArrayList<>();

    @Override
    public void confirmationDepuisListeAttente(Reservation reservation) {
        notifiedEmails.add(reservation.email());
    }

    List<String> notifiedEmails() {
        return List.copyOf(notifiedEmails);
    }
}
