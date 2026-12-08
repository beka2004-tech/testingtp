package fr.univlyon1.m1if.m1if03.trains_customers.services;

import fr.univlyon1.m1if.m1if03.trains_customers.classes.Customer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.AuthenticationException;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;

/**
 * Gestion de la connection (session ou autre) de l'utilisateur
 */
public interface ConnectionManager {

    /**
     * Permet à un client de se connecter.
     * Si le client était déjà connecté, "écrase" la session existante avec la nouvelle
     * @param request la requête HTTP contenant les informations de connexion
     * @param response la réponse HTTP dans laquelle pourra être inséré un token de connexion
     * @param customer les paramètres de la demande de connexion
     * @throws AuthenticationException si les informations de connexion sont incorrectes
     */
    void connect(HttpServletRequest request, HttpServletResponse response, Customer customer) throws AuthenticationException;

    /**
     * Réalise la déconnexion.
     * @param request la requête contenant les informations de connexion à supprimer
     * @throws IllegalStateException si le client n'était pas connecté
     */
    void disconnect(HttpServletRequest request) throws IllegalStateException;

    /**
     * Indique si le client est déjà connecté.
     * @param request la requête contenant les informations de connexion éventuelle
     * @return un booléen ...
     */
    boolean isConnected(HttpServletRequest request);

    /**
     * Renvoie l'ID du client connecté.
     * @param request la requête contenant les informations de connexion éventuelle
     * @return le login du client connecté ou null si aucun utilisateur connecté
     */
    String getCustomerId(HttpServletRequest request);

    /**
     * Met à jour le nom du client connecté.
     * @param request la requête contenant les informations de connexion éventuelle
     * @param response la réponse HTTP dans laquelle pourra être inséré un token de connexion
     * @param name le nom du client à modifier
     * @throws NamingException si le client n'existe pas
     * @throws IllegalStateException si le client n'était pas connecté
     */
    void updateCustomer(HttpServletRequest request, HttpServletResponse response, String name) throws NameNotFoundException, IllegalStateException;
}
