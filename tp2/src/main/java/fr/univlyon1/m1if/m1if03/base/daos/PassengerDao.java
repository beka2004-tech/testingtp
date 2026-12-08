package fr.univlyon1.m1if.m1if03.base.daos;

import fr.univlyon1.m1if.m1if03.base.classses.reservation.Passenger;

import java.io.Serializable;

/**
 * Implémentation de l'interface DAO pour la classe <code>Passenger</code>.
 */
public class PassengerDao extends AbstractMapDao<Passenger> {
    @Override
    protected Serializable getKeyForElement(Passenger element) {
        return element.getContact();
    }
}
