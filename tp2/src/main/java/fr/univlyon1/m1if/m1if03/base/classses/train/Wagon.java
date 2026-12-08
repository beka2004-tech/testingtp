package fr.univlyon1.m1if.m1if03.base.classses.train;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Représentation interne d'une voiture d'un train, avec capacité et liste de places réservées.
 * Note : une voiture ne sait pas à quelle classe elle appartient.
 *
 */
public abstract class Wagon {
    static final int DEFAULT_SEAT_NUMBER = 50;
    private final int number;
    private final int capacity;
    private final List<Boolean> booked;

    /**
     * @param number   le numéro de la voiture dans le train
     * @param capacity le nombre de sièges de la voiture
     * @param booked   une liste de booléens indiquant pour chaque siège s'il est déjà réservé
     */
    public Wagon(int number, int capacity, List<Boolean> booked) {
        this.number = number;
        this.capacity = capacity;
        this.booked = booked;
    }

    /**
     * Constructeur par défaut d'une voiture.
     * Crée une voiture avec <code>DEFAULT_SEAT_NUMBER</code> sièges (inoccupés).
     * @param number le numéro d'identification du wagon
     */
    public Wagon(int number) {
        this(number, DEFAULT_SEAT_NUMBER, new ArrayList<>(Collections.nCopies(DEFAULT_SEAT_NUMBER, false)));
    }

    public int number() {
        return number;
    }

    public int capacity() {
        return capacity;
    }

    public List<Boolean> booked() {
        return booked;
    }

    public abstract WagonClass getWagonClass();

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        var that = (Wagon) obj;
        return this.number == that.number &&
                this.capacity == that.capacity &&
                Objects.equals(this.booked, that.booked);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, capacity, booked);
    }

    @Override
    public String toString() {
        return "Wagon[" +
                "number=" + number + ", " +
                "capacity=" + capacity + ", " +
                "booked=" + booked + ']';
    }

    /**
     * Implémentation de la notion de "classe" d'une voiture (1ère / Business ou 2nde / normale).
     */
    public enum WagonClass {
        FIRST(2f), SECOND(1.5f);

        private final float priceCoef;

        WagonClass(float priceCoeff) {
            this.priceCoef = priceCoeff;
        }

        public float getPriceCoef() {
            return priceCoef;
        }
    }
}
