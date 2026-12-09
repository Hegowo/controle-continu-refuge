package fr.esgi.refuge.gr10.fixtures;

import fr.esgi.refuge.gr10.domaine.Randonneur;

import java.util.Collections;
import java.util.List;

public final class Hikers {

    private static final int ADULT_AGE = 35;
    private static final int CHILD_AGE = 8;

    private Hikers() {
    }

    public static Randonneur adult() {
        return aged(ADULT_AGE);
    }

    public static Randonneur child() {
        return aged(CHILD_AGE);
    }

    public static Randonneur adultMember() {
        return memberAged(ADULT_AGE);
    }

    public static Randonneur childMember() {
        return memberAged(CHILD_AGE);
    }

    public static Randonneur aged(int age) {
        return new Randonneur(age, false);
    }

    public static Randonneur memberAged(int age) {
        return new Randonneur(age, true);
    }

    public static List<Randonneur> soloHiker() {
        return List.of(adult());
    }

    public static List<Randonneur> family() {
        return List.of(adult(), adult(), child(), child());
    }

    public static List<Randonneur> alpineClubOf(int size) {
        return Collections.nCopies(size, adultMember());
    }

    public static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, adult());
    }
}
