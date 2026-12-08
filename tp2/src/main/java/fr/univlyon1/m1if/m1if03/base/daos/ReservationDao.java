package fr.univlyon1.m1if.m1if03.base.daos;

import fr.univlyon1.m1if.m1if03.base.classses.reservation.Reservation;

import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.io.Serializable;
import java.util.List;

/**
 * Implémentation de l'interface DAO pour la classe <code>Reservation</code>.
 */
public class ReservationDao extends AbstractMapDao<Reservation> {
    // pour le cache (arrondi à la seconde)
    private long lastModified = System.currentTimeMillis() / 1000 * 1000;

    @Override
    protected Serializable getKeyForElement(Reservation element) {
        return element.getId();
    }

    @Override
    public Serializable add(Reservation element) throws NameAlreadyBoundException {
        Serializable id = super.add(element);
        updateDate();
        return id;
    }

    @Override
    public void deleteById(Serializable id) throws NameNotFoundException {
        super.deleteById(id);
        updateDate();
    }

    @Override
    public void update(Serializable id, Reservation element) {
        super.update(id, element);
        updateDate();
    }

    public long getLastModified() {
        return lastModified;
    }

    private void updateDate() {
        lastModified = System.currentTimeMillis() / 1000 * 1000;
    }

    /**
     * Renvoie les réservations d'un client.
     * @param login login du client
     * @return la liste de ses réservations
     */
    public List<Reservation> findByCustomer(String login) {
        return findAll().stream()
                .filter(resa -> resa.getCreatorLogin().equals(login))
                .toList();
    }
}
