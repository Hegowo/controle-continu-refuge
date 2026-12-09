package fr.esgi.refuge.gr10.fixtures;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

public final class Clocks {

    private Clocks() {
    }

    public static Clock fixedOn(LocalDate today) {
        return Clock.fixed(today.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
    }
}
