package fr.esgi.refuge.gr10.domaine;

import java.time.LocalDate;
import java.util.List;

public class Reservation {
    public static final int NUITS_MAX = 3;

    private final int numero;
    private final String email;
    private final List<Randonneur> randonneurs;
    private final LocalDate arrivee;
    private final int nuits;
    private Statut statut = Statut.DEMANDEE;
    private int rangAttente;

    public Reservation(int numero, String email, List<Randonneur> randonneurs, LocalDate arrivee, int nuits) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email du responsable obligatoire");
        }
        if (randonneurs.isEmpty() || randonneurs.size() > Planning.CAPACITE) {
            throw new IllegalArgumentException("nombre de randonneurs invalide : " + randonneurs.size());
        }
        if (nuits < 1 || nuits > NUITS_MAX) {
            throw new IllegalArgumentException("nombre de nuits invalide : " + nuits);
        }
        this.numero = numero;
        this.email = email;
        this.randonneurs = List.copyOf(randonneurs);
        this.arrivee = arrivee;
        this.nuits = nuits;
        for (LocalDate nuit : nuitsOccupees()) {
            if (!Saison.contient(nuit)) {
                throw new IllegalArgumentException("nuit hors saison : " + nuit);
            }
        }
    }

    /** Les dates des nuits passées au refuge : l'arrivée, puis les jours suivants. */
    public List<LocalDate> nuitsOccupees() {
        return arrivee.datesUntil(arrivee.plusDays(nuits)).toList();
    }

    /** Prix total en centimes : chaque randonneur, chaque nuit. */
    public int prix() {
        return randonneurs.stream().mapToInt(Tarif::nuitee).sum() * nuits;
    }

    public int personnes() {
        return randonneurs.size();
    }

    public void confirmer() {
        statut = Statut.CONFIRMEE;
        rangAttente = 0;
    }

    public void mettreEnAttente(int rang) {
        statut = Statut.EN_ATTENTE;
        rangAttente = rang;
    }

    public void annuler() {
        statut = Statut.ANNULEE;
        rangAttente = 0;
    }

    public int numero() { return numero; }
    public String email() { return email; }
    public List<Randonneur> randonneurs() { return randonneurs; }
    public LocalDate arrivee() { return arrivee; }
    public int nuits() { return nuits; }
    public Statut statut() { return statut; }
    public int rangAttente() { return rangAttente; }

    /** Utilisé par la persistance pour recharger une réservation telle qu'elle a été enregistrée. */
    public void restaurer(Statut statut, int rangAttente) {
        this.statut = statut;
        this.rangAttente = rangAttente;
    }

    @Override
    public String toString() {
        return "Reservation n°" + numero + " (" + personnes() + " pers., " + arrivee + ", " + nuits + " nuit(s), " + statut + ")";
    }
}
