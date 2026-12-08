package fr.univlyon1.m1if.m1if03.base.exceptions;

public class AlreadyOccupiedSeatException extends RuntimeException {
    public AlreadyOccupiedSeatException(String message) {
        super(message);
    }
}
