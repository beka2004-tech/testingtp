package fr.univlyon1.m1if.m1if03.base.classses.train;

import java.util.List;

public class FirstClassWagon extends Wagon {
    public FirstClassWagon(int number, int capacity, List<Boolean> booked) {
        super(number, capacity, booked);
    }

    public FirstClassWagon(int number) {
        super(number);
    }

    public Wagon.WagonClass getWagonClass() {
        return Wagon.WagonClass.FIRST;
    }
}
