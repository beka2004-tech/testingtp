package fr.univlyon1.m1if.m1if03.base.classses.geography;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static fr.univlyon1.m1if.m1if03.base.classses.geography.Stop.FORMATTER;

class StopTest {

    @Test
    void compareTo() {
        Station station1 = new Station("station1", "city1", "country1");
        Station station2 = new Station("station2", "city2", "country2");
        Stop stop1 = new Stop(station1, LocalDateTime.from(FORMATTER.parse("2026-01-01 00:00")));
        Stop stop2 = new Stop(station2, LocalDateTime.from(FORMATTER.parse("2025-12-31 23:59")));
        assertTrue(stop1.compareTo(stop2) > 0);
    }
}
