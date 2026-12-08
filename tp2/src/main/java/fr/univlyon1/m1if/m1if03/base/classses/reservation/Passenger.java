package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import java.util.Objects;

/**
 * Représente un passager d'un train.
 */
public class Passenger {
    private String firstName;
    private String lastName;
    private final String contact;

    /**
     * @param firstName le prénom du passager
     * @param lastName  le nom de famille du passager
     * @param contact   le numéro de téléphone ou l'adresse mail du passager
     */
    public Passenger(String firstName, String lastName, String contact) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.contact = contact;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getContact() {
        return contact;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Passenger passenger = (Passenger) o;
        return Objects.equals(firstName, passenger.firstName) && Objects.equals(lastName, passenger.lastName) && Objects.equals(contact, passenger.contact);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, contact);
    }

    @Override
    public String toString() {
        return "<strong>" + firstName + " " + lastName + "</strong>, (" + contact + ")";
    }
}
