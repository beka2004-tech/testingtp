package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import fr.univlyon1.m1if.m1if03.base.model.Geography;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.exceptions.NoSuchConnectionException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.NameNotFoundException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TravelTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(TravelTest.class);

    private static final Geography geography = new Geography();
    private static  Travel travel1, travel2;

    @BeforeAll
    static void init() throws NameNotFoundException, NoSuchConnectionException {

        travel1 = geography.findConnection("Paris-Gare-de-Lyon", "Marseille-Saint-Charles", LocalDateTime.from(Stop.FORMATTER.parse("2026-08-31 07:00"))).getFirst();
        travel2 = geography.findConnection("Strasbourg", "Nancy-Ville", LocalDateTime.from(Stop.FORMATTER.parse("2026-08-31 06:00"))).getFirst();
    }

    @Test
    void duration() {
        assertEquals(216, travel1.getDuration().toMinutes());
        assertEquals(203, travel2.getDuration().toMinutes());
    }

    @Test
    void price() throws NameNotFoundException {
        Travel t1bis = new Travel(travel1.getTrainNb(), travel1.getDeparture(), travel1.getArrival(), 1, 1);
        LOGGER.info("Travel 1 bis: {}", t1bis);
        Travel t2bis = new Travel(travel2.getTrainNb(), travel2.getDeparture(), travel2.getArrival(), 3, 10);
        LOGGER.info("Travel 2 bis: {}", t2bis);

        // Le prix a besoin du train, qu'on récupère dans Geography grâce au numéro stocké dans le trajet
        assertTrue(t1bis.getPrice(geography.getTrainByNumber(t1bis.getTrainNb()))
                > t2bis.getPrice(geography.getTrainByNumber(t2bis.getTrainNb())));
    }
}
