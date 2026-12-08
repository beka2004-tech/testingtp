package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import java.util.Objects;

/**
 * Client du système de réservation.
 * Cette classe pourra être améliorée dans la suite de l'UE.
 */
public class Customer {
    private final String login;
    private String name;

    public Customer(String login, String name) {
        this.login = login;
        this.name = name;
    }

    public String getLogin() {
        return login;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(login, name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Customer customer = (Customer) o;
        return login.equals(customer.login) && name.equals(customer.name);
    }

    @Override
    public String toString() {
        return "<strong>" + login + "</strong> (" + name + ")";
    }
}
