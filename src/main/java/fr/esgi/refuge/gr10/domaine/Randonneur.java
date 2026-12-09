package fr.esgi.refuge.gr10.domaine;

/** Un randonneur : son âge à l'arrivée, et s'il est adhérent d'un club alpin. */
public record Randonneur(int age, boolean adherent) {
    public Randonneur {
        if (age < 0) {
            throw new IllegalArgumentException("âge invalide : " + age);
        }
    }
}
