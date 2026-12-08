package fr.univlyon1.m1if.m1if03.trains_customers.services;

import org.springframework.beans.factory.annotation.Autowired;
import fr.univlyon1.m1if.m1if03.trains_customers.classes.Customer;
import fr.univlyon1.m1if.m1if03.trains_customers.daos.CustomerDao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import javax.naming.AuthenticationException;
import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;

@Service
public class HttpSessionConnectionManager implements ConnectionManager {
    private CustomerDao userDao;

    // Injection des dépendances

    /**
     * Méthode destinée à l'injection du DAO par le conteneur.
     * @param userDao DAO instancié par le conteneur dans la classe de configuration (<code>CustomersSpringBootApplication</code>)
     */
    //TODO annoter cette méthode pour l'injection de dépendances par Spring
    @Autowired
    public void setCustomerDao(CustomerDao userDao) {
        this.userDao = userDao;
    }

    // Méthodes de service

    @Override
    public void connect(HttpServletRequest request, HttpServletResponse response, Customer customer) throws AuthenticationException {
        try {
            Customer existingCustomer = userDao.findOne(customer.getLogin());
            // L'utilisateur existe déjà, on vérifie que le nom correspond
            if(!existingCustomer.getName().equals(customer.getName())) {
                throw new AuthenticationException("Le nom associé au login ne correspond pas.");
            }
        } catch (NameNotFoundException e) {
            // L'utilisateur n'existe pas encore, on peut l'ajouter
            HttpSession session = request.getSession(true);
            session.setAttribute("user", customer);
            try {
                userDao.add(customer);
            } catch (NameAlreadyBoundException ignored) {}
        }
    }

    @Override
    public void disconnect(HttpServletRequest request) throws IllegalStateException {
        HttpSession session = request.getSession(false);
        if(session == null || session.getAttribute("user") == null || !(session.getAttribute("user") instanceof Customer)) {
            throw new IllegalStateException("Le client n'était pas connecté.");
        }
        session.invalidate();
    }

    @Override
    public boolean isConnected(HttpServletRequest request) {
        // Note :
        //   le paramètre false dans request.getSession(false) permet de récupérer null si la session n'est pas déjà créée.
        //   Sinon, l'appel de la méthode getSession() la crée automatiquement.
        return request.getSession(false) != null;
    }

    @Override
    public String getCustomerId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return ((Customer) session.getAttribute("user")).getLogin();
    }

    @Override
    public void updateCustomer(HttpServletRequest request, HttpServletResponse response, String name) throws NameNotFoundException, IllegalStateException {
        HttpSession session = request.getSession(false);
        if(session == null ||
                session.getAttribute("user") == null ||
                !(session.getAttribute("user") instanceof Customer user)) // la variable user est définie dans ce bloc (pattern variable)
        {
            throw new IllegalStateException("Le client n'était pas connecté.");
        }
        if(userDao.findOne(user.getLogin()) == null) {
            throw new NameNotFoundException("Le client n'existe pas dans le DAO.");
        }
        user.setName(name);
        session.setAttribute("user", user);
        userDao.update(user.getLogin(), user);
    }
}
