package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Tirage;

import java.util.Comparator;
import java.util.List;

class TirageStub implements Tirage {

    private final List<String> drawnEmails;

    TirageStub(String... drawnEmails) {
        this.drawnEmails = List.of(drawnEmails);
    }

    @Override
    public List<Reservation> ordonner(List<Reservation> requests) {
        if (drawnEmails.isEmpty()) {
            return requests;
        }
        return requests.stream()
                .sorted(Comparator.comparingInt(request -> drawnEmails.indexOf(request.email())))
                .toList();
    }
}
