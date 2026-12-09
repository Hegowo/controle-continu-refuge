package fr.esgi.refuge.gr10.infrastructure;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.ReservationRepository;
import fr.esgi.refuge.gr10.domaine.Statut;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Une réservation par ligne : numero;email;arrivee;nuits;statut;rang;randonneurs
 * avec randonneurs au format age:adherent, séparés par des virgules (ex. 34:true,8:false).
 */
public class FichierReservationRepository implements ReservationRepository {
    private final Path fichier;

    public FichierReservationRepository(Path fichier) {
        this.fichier = fichier;
    }

    @Override
    public int prochainNumero() {
        return toutes().stream().mapToInt(Reservation::numero).max().orElse(0) + 1;
    }

    @Override
    public void enregistrer(Reservation reservation) {
        List<Reservation> reservations = new ArrayList<>(toutes());
        reservations.removeIf(r -> r.numero() == reservation.numero());
        reservations.add(reservation);
        reservations.sort((a, b) -> Integer.compare(a.numero(), b.numero()));
        try {
            Files.write(fichier, reservations.stream().map(FichierReservationRepository::ligne).toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public List<Reservation> toutes() {
        if (!Files.exists(fichier)) {
            return List.of();
        }
        try {
            return Files.readAllLines(fichier).stream()
                    .filter(l -> !l.isBlank())
                    .map(FichierReservationRepository::lire)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String ligne(Reservation r) {
        String randonneurs = String.join(",", r.randonneurs().stream()
                .map(p -> p.age() + ":" + p.adherent()).toList());
        return String.join(";", String.valueOf(r.numero()), r.email(), r.arrivee().toString(),
                String.valueOf(r.nuits()), r.statut().name(), String.valueOf(r.rangAttente()), randonneurs);
    }

    private static Reservation lire(String ligne) {
        String[] champs = ligne.split(";");
        if (champs.length != 7) {
            throw new IllegalStateException("ligne illisible : " + ligne);
        }
        List<Randonneur> randonneurs = Arrays.stream(champs[6].split(","))
                .map(p -> p.split(":"))
                .map(p -> new Randonneur(Integer.parseInt(p[0]), Boolean.parseBoolean(p[1])))
                .toList();
        Reservation reservation = new Reservation(Integer.parseInt(champs[0]), champs[1], randonneurs,
                LocalDate.parse(champs[2]), Integer.parseInt(champs[3]));
        reservation.restaurer(Statut.valueOf(champs[4]), Integer.parseInt(champs[5]));
        return reservation;
    }
}
