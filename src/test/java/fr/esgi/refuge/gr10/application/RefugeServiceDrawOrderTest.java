package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceDrawOrderTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final LocalDate JULY_10 = LocalDate.of(2026, 7, 10);
    private static final String ALICE = "alice@refuge.fr";
    private static final String BRUNO = "bruno@refuge.fr";
    private static final String CHLOE = "chloe@refuge.fr";

    @Test
    void firstDrawnGroupTakesTheBedsWhenTwoGroupsCannotBothFit() {
        RefugeService service = serviceDrawing(ALICE, BRUNO, CHLOE);
        Reservation alice = service.demander(ALICE, groupOf(20), JULY_10, 1);
        Reservation bruno = service.demander(BRUNO, groupOf(20), JULY_10, 1);
        Reservation chloe = service.demander(CHLOE, groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(alice.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(bruno.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(chloe.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void anotherDrawOfTheSameRequestsConfirmsAnotherGroup() {
        RefugeService service = serviceDrawing(BRUNO, ALICE, CHLOE);
        Reservation alice = service.demander(ALICE, groupOf(20), JULY_10, 1);
        Reservation bruno = service.demander(BRUNO, groupOf(20), JULY_10, 1);
        Reservation chloe = service.demander(CHLOE, groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(alice.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(bruno.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(chloe.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void groupDrawnLastWaitsWhenEarlierDrawsFilledTheRefuge() {
        RefugeService service = serviceDrawing(CHLOE, BRUNO, ALICE);
        Reservation alice = service.demander(ALICE, groupOf(20), JULY_10, 1);
        Reservation bruno = service.demander(BRUNO, groupOf(20), JULY_10, 1);
        Reservation chloe = service.demander(CHLOE, groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(alice.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(bruno.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(chloe.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void waitingRanksFollowTheDrawNotTheRequestOrder() {
        RefugeService service = serviceDrawing(ALICE, CHLOE, BRUNO);
        service.demander(ALICE, groupOf(30), JULY_10, 1);
        Reservation bruno = service.demander(BRUNO, groupOf(5), JULY_10, 1);
        Reservation chloe = service.demander(CHLOE, groupOf(5), JULY_10, 1);

        service.attribuer();

        assertThat(chloe.rangAttente()).isEqualTo(1);
        assertThat(bruno.rangAttente()).isEqualTo(2);
    }

    private static RefugeService serviceDrawing(String... drawnEmails) {
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        return new RefugeService(new ReservationRepositoryFake(), new TirageStub(drawnEmails), new NotifierDummy(), clock);
    }

    private static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, new Randonneur(35, false));
    }
}
