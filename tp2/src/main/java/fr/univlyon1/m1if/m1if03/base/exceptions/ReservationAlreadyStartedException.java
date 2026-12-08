package fr.univlyon1.m1if.m1if03.base.exceptions;

public class ReservationAlreadyStartedException extends RuntimeException {
    public ReservationAlreadyStartedException(String message) {
        super(message);
    }
}
