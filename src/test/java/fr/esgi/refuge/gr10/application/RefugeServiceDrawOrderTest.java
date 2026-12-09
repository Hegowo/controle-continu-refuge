package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.Leads.BRUNO;
import static fr.esgi.refuge.gr10.fixtures.Leads.CHLOE;
import static fr.esgi.refuge.gr10.fixtures.ReservationAssert.assertThatReservation;

class RefugeServiceDrawOrderTest {

    @Test
    void firstDrawnGroupTakesTheBedsWhenTwoGroupsCannotBothFit() {
        RefugeScenario refuge = aRefuge().drawing(ALICE, BRUNO, CHLOE);
        Reservation alice = refuge.request(ALICE, 20);
        Reservation bruno = refuge.request(BRUNO, 20);
        Reservation chloe = refuge.request(CHLOE, 10);

        refuge.service().attribuer();

        assertThatReservation(alice).isConfirmed();
        assertThatReservation(bruno).isWaiting();
        assertThatReservation(chloe).isConfirmed();
    }

    @Test
    void anotherDrawOfTheSameRequestsConfirmsAnotherGroup() {
        RefugeScenario refuge = aRefuge().drawing(BRUNO, ALICE, CHLOE);
        Reservation alice = refuge.request(ALICE, 20);
        Reservation bruno = refuge.request(BRUNO, 20);
        Reservation chloe = refuge.request(CHLOE, 10);

        refuge.service().attribuer();

        assertThatReservation(alice).isWaiting();
        assertThatReservation(bruno).isConfirmed();
        assertThatReservation(chloe).isConfirmed();
    }

    @Test
    void groupDrawnLastWaitsWhenEarlierDrawsFilledTheRefuge() {
        RefugeScenario refuge = aRefuge().drawing(CHLOE, BRUNO, ALICE);
        Reservation alice = refuge.request(ALICE, 20);
        Reservation bruno = refuge.request(BRUNO, 20);
        Reservation chloe = refuge.request(CHLOE, 10);

        refuge.service().attribuer();

        assertThatReservation(alice).isWaiting();
        assertThatReservation(bruno).isConfirmed();
        assertThatReservation(chloe).isConfirmed();
    }

    @Test
    void waitingRanksFollowTheDrawNotTheRequestOrder() {
        RefugeScenario refuge = aRefuge().drawing(ALICE, CHLOE, BRUNO);
        refuge.request(ALICE, 30);
        Reservation bruno = refuge.request(BRUNO, 5);
        Reservation chloe = refuge.request(CHLOE, 5);

        refuge.service().attribuer();

        assertThatReservation(chloe).isWaitingAtRank(1);
        assertThatReservation(bruno).isWaitingAtRank(2);
    }
}
