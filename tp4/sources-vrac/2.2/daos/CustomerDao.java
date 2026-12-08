package fr.univlyon1.m1if.m1if03.trains-customers.daos;

import fr.univlyon1.m1if.m1if03.trains-customers.classses.Customer;

import javax.naming.NameNotFoundException;
import java.io.Serializable;

/**
 * Exemple d'implémentation de l'interface DAO pour la classe <code>Customer</code>.
 *
 * @author Lionel Médini
 */
public class CustomerDao extends AbstractMapDao<Customer> {
    //<editor-fold desc="Implémentation de la méthode de la classe générique">
    @Override
    protected Serializable getKeyForElement(Customer element) {
        return element.getLogin();
    }
    //</editor-fold>

    //<editor-fold desc="Méthode métier spécifique au DAO d'utilisateurs">
    /**
     * Renvoie un utilisateur à partir de son nom.<br>
     * Renvoie le premier utilisateur trouvé avec le nom demandé.
     * @param name le nom à rechercher
     * @return un <code>Customer</code> dont le nom est celui passé en paramètre
     * @throws NameNotFoundException Si le nom de l'utilisateur à rechercher n'a pas été trouvé
     */
    public Customer findByName(String name) throws NameNotFoundException {
        for(Customer customer: this.getCollection().values()) {
            if(customer.getName().equals(name)) {
                return customer;
            }
        }
        throw new NameNotFoundException(name);
    }
    //</editor-fold>
}
