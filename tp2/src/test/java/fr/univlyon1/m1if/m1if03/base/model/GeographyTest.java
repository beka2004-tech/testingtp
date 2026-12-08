package fr.univlyon1.m1if.m1if03.base.model;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.exceptions.NoSuchConnectionException;
import fr.univlyon1.m1if.m1if03.base.utils.DataGenerator;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.NameNotFoundException;
import java.time.Duration;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class GeographyTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeographyTest.class);

    private final Geography geography = new Geography();

    private void init() {
        for (Station s : DataGenerator.stations) {
            geography.addStation(s);
        }
        for (Train t : DataGenerator.trains) {
            geography.addTrain(t);
        }
    }

    private void addSomeConnections() throws NameNotFoundException {
        geography.addConnection("Paris", "TGV-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:30")));
        geography.addConnection("Lyon", "TGV-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 14:30")));
        geography.addConnection("Lyon", "TER-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 16:30")));
        geography.addConnection("Grenoble", "TER-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 20:30")));
        geography.addConnection("Strasbourg", "TER-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-10-01 20:30")));
        geography.addConnection("Paris", "TER-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-11-01 10:00")));
        geography.addConnection("Paris", "TGV-2", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 14:30")));
        geography.addConnection("Grenoble", "TGV-2", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 18:00")));
    }

    @Test
    void testAddConnection() {
        init();
        assertDoesNotThrow(this::addSomeConnections);
        assertThrows(NameNotFoundException.class, () -> geography.addConnection("Port Naouk", "TGV-1", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:30"))));
    }

    @Test
    void testConnection() {
        init();
        assertDoesNotThrow(this::addSomeConnections);

        assertDoesNotThrow(() -> geography.findConnection("Paris", "Lyon", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:00"))));
        assertDoesNotThrow(() -> geography.findConnection("Paris", "Grenoble", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:00"))));

        assertThrows(NoSuchConnectionException.class, () -> geography.findConnection("Paris", "Lyon", LocalDateTime.from(Stop.FORMATTER.parse("2026-10-01 12:00"))));
        assertThrows(NoSuchConnectionException.class, () -> geography.findConnection("Strasbourg", "Lyon", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:00"))));
        assertThrows(NameNotFoundException.class, () -> geography.findConnection("Paris", "Pétaouchnok", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:00"))));

        assertThrows(NoSuchConnectionException.class, () -> geography.findConnection("Lyon", "Paris", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 16:30")).plus(Duration.ofMinutes(10))));
        assertThrows(NoSuchConnectionException.class, () -> geography.findConnection("Lyon", "Lyon", LocalDateTime.from(Stop.FORMATTER.parse("2026-09-01 12:00"))));
    }

    @Test
    void testReadStations() {
        assertDoesNotThrow(geography::readStations);
    }
    @Test
    void testReadTrains() {
        assertDoesNotThrow(geography::readTrains);
    }
    @Test
    void testReadStops() {
        geography.readStations();
        geography.readTrains();
        assertDoesNotThrow(geography::readStops);
        assertDoesNotThrow(() -> geography.findConnection("Paris-Gare-de-Lyon", "Grenoble", LocalDateTime.from(Stop.FORMATTER.parse("2026-08-31 01:00"))));
    }
}