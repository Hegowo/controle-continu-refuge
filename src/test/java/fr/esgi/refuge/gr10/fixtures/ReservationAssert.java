package fr.esgi.refuge.gr10.fixtures;

import fr.esgi.refuge.gr10.domaine.Reservation;
import fr.esgi.refuge.gr10.domaine.Statut;
import org.assertj.core.api.AbstractAssert;

public final class ReservationAssert extends AbstractAssert<ReservationAssert, Reservation> {

    private ReservationAssert(Reservation actual) {
        super(actual, ReservationAssert.class);
    }

    public static ReservationAssert assertThatReservation(Reservation actual) {
        return new ReservationAssert(actual);
    }

    public ReservationAssert isRequested() {
        return hasStatus(Statut.DEMANDEE);
    }

    public ReservationAssert isConfirmed() {
        return hasStatus(Statut.CONFIRMEE);
    }

    public ReservationAssert isWaiting() {
        return hasStatus(Statut.EN_ATTENTE);
    }

    public ReservationAssert isCancelled() {
        return hasStatus(Statut.ANNULEE);
    }

    public ReservationAssert isWaitingAtRank(int expectedRank) {
        isWaiting();
        if (actual.rangAttente() != expectedRank) {
            failWithMessage("Expected reservation of <%s> to wait at rank <%d> but was at rank <%d>",
                    actual.email(), expectedRank, actual.rangAttente());
        }
        return this;
    }

    private ReservationAssert hasStatus(Statut expected) {
        isNotNull();
        if (actual.statut() != expected) {
            failWithMessage("Expected reservation of <%s> to be <%s> but was <%s>",
                    actual.email(), expected, actual.statut());
        }
        return this;
    }
}
