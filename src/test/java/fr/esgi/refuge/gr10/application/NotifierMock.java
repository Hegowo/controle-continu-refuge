package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Reservation;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NotifierMock implements Notifier {

    private final List<String> expectedEmails = new ArrayList<>();
    private final List<String> notifiedEmails = new ArrayList<>();

    void expectNotificationOf(String email) {
        expectedEmails.add(email);
    }

    @Override
    public void confirmationDepuisListeAttente(Reservation reservation) {
        notifiedEmails.add(reservation.email());
    }

    void verify() {
        assertThat(notifiedEmails)
                .as("leads notified of a confirmation from the waiting list")
                .containsExactlyElementsOf(expectedEmails);
    }
}
