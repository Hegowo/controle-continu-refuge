package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static fr.esgi.refuge.gr10.application.RefugeScenario.aRefuge;
import static fr.esgi.refuge.gr10.fixtures.Hikers.family;
import static fr.esgi.refuge.gr10.fixtures.Leads.ALICE;
import static fr.esgi.refuge.gr10.fixtures.Leads.BRUNO;
import static fr.esgi.refuge.gr10.fixtures.Leads.CHLOE;
import static fr.esgi.refuge.gr10.fixtures.ReservationAssert.assertThatReservation;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_10;
import static fr.esgi.refuge.gr10.fixtures.SeasonDates.JULY_11;
import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceAllocationTest {

    private RefugeScenario refuge;
    private RefugeService service;

    @BeforeEach
    void setUp() {
        refuge = aRefuge();
        service = refuge.service();
    }

    @Test
    void newRequestIsStoredWithRequestedStatus() {
        Reservation request = service.demander(ALICE, family(), JULY_10, 1);

        assertThatReservation(request).isRequested();
        assertThat(refuge.reservations()).containsExactly(request);
    }

    @Test
    void requestThatFitsInFreeBedsIsConfirmed() {
        Reservation request = refuge.request(ALICE, 4);

        service.attribuer();

        assertThatReservation(request).isConfirmed();
    }

    @Test
    void groupOfThirtyFillsTheRefugeAndIsConfirmed() {
        Reservation request = refuge.request(ALICE, 30);

        service.attribuer();

        assertThatReservation(request).isConfirmed();
    }

    @Test
    void requestTakingExactlyTheRemainingBedsIsConfirmed() {
        refuge.request(ALICE, 20);
        Reservation tenBeds = refuge.request(BRUNO, 10);

        service.attribuer();

        assertThatReservation(tenBeds).isConfirmed();
    }

    @Test
    void requestExceedingRemainingBedsByOneGoesToWaitingList() {
        refuge.request(ALICE, 20);
        Reservation elevenBeds = refuge.request(BRUNO, 11);

        service.attribuer();

        assertThatReservation(elevenBeds).isWaitingAtRank(1);
    }

    @Test
    void smallGroupIsConfirmedAfterALargerGroupThatDoesNotFit() {
        Reservation first = refuge.request(ALICE, 20);
        Reservation tooLarge = refuge.request(BRUNO, 15);
        Reservation small = refuge.request(CHLOE, 10);

        service.attribuer();

        assertThatReservation(first).isConfirmed();
        assertThatReservation(tooLarge).isWaiting();
        assertThatReservation(small).isConfirmed();
    }

    @Test
    void singleFullNightSendsTheWholeStayToWaitingList() {
        refuge.request(ALICE, 30, JULY_11, 1);
        Reservation twoNights = refuge.request(BRUNO, 1, JULY_10, 2);

        service.attribuer();

        assertThatReservation(twoNights).isWaiting();
    }

    @Test
    void fullGroupsOnDifferentNightsAreBothConfirmed() {
        Reservation onJuly10 = refuge.request(ALICE, 30, JULY_10, 1);
        Reservation onJuly11 = refuge.request(BRUNO, 30, JULY_11, 1);

        service.attribuer();

        assertThatReservation(onJuly10).isConfirmed();
        assertThatReservation(onJuly11).isConfirmed();
    }

    @Test
    void waitingRequestsAreRankedInDrawOrder() {
        refuge.request(ALICE, 30);
        Reservation second = refuge.request(BRUNO, 5);
        Reservation third = refuge.request(CHLOE, 3);

        service.attribuer();

        assertThatReservation(second).isWaitingAtRank(1);
        assertThatReservation(third).isWaitingAtRank(2);
    }

    @Test
    void laterWaitingRequestIsRankedAfterTheExistingWaitingList() {
        refuge.request(ALICE, 30);
        refuge.request(BRUNO, 5);
        service.attribuer();
        Reservation late = refuge.request(CHLOE, 3);

        service.attribuer();

        assertThatReservation(late).isWaitingAtRank(2);
    }

    @Test
    void laterAllocationTakesAlreadyConfirmedBedsIntoAccount() {
        refuge.request(ALICE, 25);
        service.attribuer();
        Reservation late = refuge.request(BRUNO, 6);

        service.attribuer();

        assertThatReservation(late).isWaiting();
    }
}
