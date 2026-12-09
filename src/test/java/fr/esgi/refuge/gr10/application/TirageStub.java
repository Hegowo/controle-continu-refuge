package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Tirage;

import java.util.List;

class TirageStub implements Tirage {

    @Override
    public List<Reservation> ordonner(List<Reservation> requests) {
        return requests;
    }
}
