package fr.univlyon1.m1if.m1if03.base.classses.train;

import java.util.List;

public class SecondClassWagon extends Wagon {
    public SecondClassWagon(int number, int capacity, List<Boolean> booked) {
        super(number, capacity, booked);
    }

    public SecondClassWagon(int number) {
        super(number);
    }

    public WagonClass getWagonClass() {
        return Wagon.WagonClass.SECOND;
    }
}
