package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import fr.univlyon1.m1if.m1if03.base.model.Geography;
import fr.univlyon1.m1if.m1if03.base.utils.DataGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReservationTest {
    private static final Geography geography = new Geography();
    private static Customer[] customers;
    private static Passenger[] passengers;
    private Reservation[] resas;

    @BeforeAll
    static void init() {
        customers = DataGenerator.generateCustomers();
        passengers = DataGenerator.generatePassengers();
    }

    @BeforeEach
    void setup() {
        resas = DataGenerator.generateReservations(geography, customers, passengers, 50);
    }

    @Test
    void duration() {
        for(Reservation r: resas) {
            if(r != null) {
                assertDoesNotThrow(r::getDuration);
            }
        }
    }

    @Test
    void price() {
        //TODO Améliorer et faire en sorte que le prix soit la somme des trajets
        for(Reservation r: resas) {
            if(r != null) {
                assertDoesNotThrow(() -> r.getPrice(geography));
            }
        }
    }
}
