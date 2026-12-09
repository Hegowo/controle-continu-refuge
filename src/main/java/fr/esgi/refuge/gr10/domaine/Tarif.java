package fr.esgi.refuge.gr10.domaine;

/** Prix d'une nuitée, en centimes, pour un randonneur. */
public final class Tarif {
    static final int NUITEE_ADULTE = 2_500;
    static final int AGE_ADULTE = 12;
    static final int REMISE_ADHERENT_POURCENT = 30;

    private Tarif() {
    }

    public static int nuitee(Randonneur randonneur) {
        int prix = randonneur.age() <= AGE_ADULTE ? NUITEE_ADULTE / 2 : NUITEE_ADULTE;
        if (randonneur.adherent()) {
            prix = prix * (100 - REMISE_ADHERENT_POURCENT) / 100;
        }
        return prix;
    }
}
