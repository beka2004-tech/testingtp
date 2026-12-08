package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerTest {
    private final Customer customer = new Customer("toto", "Xyz");

    @Test
    void getLogin() {
        assertEquals("toto", customer.getLogin());
    }

    @Test
    void getName() {
        assertEquals("Xyz", customer.getName());
    }

    @Test
    void setName() {
        customer.setName("Abc");
        assertEquals("Abc", customer.getName());
    }
}
