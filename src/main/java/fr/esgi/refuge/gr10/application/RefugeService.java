package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Notifier;
import fr.esgi.refuge.gr10.domaine.Planning;
import fr.esgi.refuge.gr10.domaine.PolitiqueAnnulation;
import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.ReservationRepository;
import fr.esgi.refuge.gr10.domaine.Statut;
import fr.esgi.refuge.gr10.domaine.Tirage;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class RefugeService {
    private final ReservationRepository repository;
    private final Tirage tirage;
    private final Notifier notifier;
    private final Clock horloge;

    public RefugeService(ReservationRepository repository, Tirage tirage, Notifier notifier, Clock horloge) {
        this.repository = repository;
        this.tirage = tirage;
        this.notifier = notifier;
        this.horloge = horloge;
    }

    public Reservation demander(String email, List<Randonneur> randonneurs, LocalDate arrivee, int nuits) {
        Reservation reservation = new Reservation(repository.prochainNumero(), email, randonneurs, arrivee, nuits);
        repository.enregistrer(reservation);
        return reservation;
    }

    /** Attribue les places aux demandes, dans l'ordre du tirage. */
    public void attribuer() {
        Planning planning = new Planning(avecStatut(Statut.CONFIRMEE));
        int rang = avecStatut(Statut.EN_ATTENTE).size();
        for (Reservation demande : tirage.ordonner(avecStatut(Statut.DEMANDEE))) {
            if (planning.peutAccueillir(demande)) {
                demande.confirmer();
                planning.ajouter(demande);
            } else {
                demande.mettreEnAttente(++rang);
            }
            repository.enregistrer(demande);
        }
    }

    /** Annule une réservation et renvoie le montant remboursé, en centimes. */
    public int annuler(Reservation reservation) {
        Statut statut = reservation.statut();
        if (statut == Statut.ANNULEE) {
            throw new IllegalStateException("réservation déjà annulée : " + reservation.numero());
        }
        reservation.annuler();
        repository.enregistrer(reservation);
        if (statut != Statut.CONFIRMEE) {
            return 0;
        }
        int rembourse = PolitiqueAnnulation.remboursement(reservation.prix(), LocalDate.now(horloge), reservation.arrivee());
        confirmerDepuisListeAttente();
        return rembourse;
    }

    private void confirmerDepuisListeAttente() {
        Planning planning = new Planning(avecStatut(Statut.CONFIRMEE));
        List<Reservation> enAttente = avecStatut(Statut.EN_ATTENTE).stream()
                .sorted(Comparator.comparingInt(Reservation::rangAttente))
                .toList();
        for (Reservation reservation : enAttente) {
            if (planning.peutAccueillir(reservation)) {
                reservation.confirmer();
                planning.ajouter(reservation);
                repository.enregistrer(reservation);
                notifier.confirmationDepuisListeAttente(reservation);
            }
        }
    }

    private List<Reservation> avecStatut(Statut statut) {
        return repository.toutes().stream().filter(r -> r.statut() == statut).toList();
    }
}
