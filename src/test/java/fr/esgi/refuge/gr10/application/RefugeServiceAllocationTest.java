package fr.esgi.refuge.gr10.application;

import fr.esgi.refuge.gr10.domaine.Randonneur;
import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RefugeServiceAllocationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 7, 1);
    private static final LocalDate JULY_10 = LocalDate.of(2026, 7, 10);
    private static final LocalDate JULY_11 = LocalDate.of(2026, 7, 11);

    private ReservationRepositoryFake repository;
    private RefugeService service;

    @BeforeEach
    void setUp() {
        repository = new ReservationRepositoryFake();
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new RefugeService(repository, new TirageStub(), new NotifierDummy(), clock);
    }

    @Test
    void newRequestIsStoredWithRequestedStatus() {
        Reservation request = service.demander("alice@refuge.fr", groupOf(4), JULY_10, 1);

        assertThat(request.statut()).isEqualTo(Statut.DEMANDEE);
        assertThat(repository.toutes()).containsExactly(request);
    }

    @Test
    void requestThatFitsInFreeBedsIsConfirmed() {
        Reservation request = service.demander("alice@refuge.fr", groupOf(4), JULY_10, 1);

        service.attribuer();

        assertThat(request.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void groupOfThirtyFillsTheRefugeAndIsConfirmed() {
        Reservation request = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);

        service.attribuer();

        assertThat(request.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void requestTakingExactlyTheRemainingBedsIsConfirmed() {
        service.demander("alice@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation tenBeds = service.demander("bruno@refuge.fr", groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(tenBeds.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void requestExceedingRemainingBedsByOneGoesToWaitingList() {
        service.demander("alice@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation elevenBeds = service.demander("bruno@refuge.fr", groupOf(11), JULY_10, 1);

        service.attribuer();

        assertThat(elevenBeds.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(elevenBeds.rangAttente()).isEqualTo(1);
    }

    @Test
    void smallGroupIsConfirmedAfterALargerGroupThatDoesNotFit() {
        Reservation first = service.demander("alice@refuge.fr", groupOf(20), JULY_10, 1);
        Reservation tooLarge = service.demander("bruno@refuge.fr", groupOf(15), JULY_10, 1);
        Reservation small = service.demander("chloe@refuge.fr", groupOf(10), JULY_10, 1);

        service.attribuer();

        assertThat(first.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(tooLarge.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(small.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void singleFullNightSendsTheWholeStayToWaitingList() {
        service.demander("alice@refuge.fr", groupOf(30), JULY_11, 1);
        Reservation twoNights = service.demander("bruno@refuge.fr", groupOf(1), JULY_10, 2);

        service.attribuer();

        assertThat(twoNights.statut()).isEqualTo(Statut.EN_ATTENTE);
    }

    @Test
    void fullGroupsOnDifferentNightsAreBothConfirmed() {
        Reservation onJuly10 = service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation onJuly11 = service.demander("bruno@refuge.fr", groupOf(30), JULY_11, 1);

        service.attribuer();

        assertThat(onJuly10.statut()).isEqualTo(Statut.CONFIRMEE);
        assertThat(onJuly11.statut()).isEqualTo(Statut.CONFIRMEE);
    }

    @Test
    void waitingRequestsAreRankedInDrawOrder() {
        service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        Reservation second = service.demander("bruno@refuge.fr", groupOf(5), JULY_10, 1);
        Reservation third = service.demander("chloe@refuge.fr", groupOf(3), JULY_10, 1);

        service.attribuer();

        assertThat(second.rangAttente()).isEqualTo(1);
        assertThat(third.rangAttente()).isEqualTo(2);
    }

    @Test
    void laterWaitingRequestIsRankedAfterTheExistingWaitingList() {
        service.demander("alice@refuge.fr", groupOf(30), JULY_10, 1);
        service.demander("bruno@refuge.fr", groupOf(5), JULY_10, 1);
        service.attribuer();
        Reservation late = service.demander("chloe@refuge.fr", groupOf(3), JULY_10, 1);

        service.attribuer();

        assertThat(late.statut()).isEqualTo(Statut.EN_ATTENTE);
        assertThat(late.rangAttente()).isEqualTo(2);
    }

    @Test
    void laterAllocationTakesAlreadyConfirmedBedsIntoAccount() {
        service.demander("alice@refuge.fr", groupOf(25), JULY_10, 1);
        service.attribuer();
        Reservation late = service.demander("bruno@refuge.fr", groupOf(6), JULY_10, 1);

        service.attribuer();

        assertThat(late.statut()).isEqualTo(Statut.EN_ATTENTE);
    }

    private static List<Randonneur> groupOf(int size) {
        return Collections.nCopies(size, new Randonneur(35, false));
    }
}
