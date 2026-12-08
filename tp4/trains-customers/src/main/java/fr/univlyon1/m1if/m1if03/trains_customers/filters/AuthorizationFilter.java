
package fr.univlyon1.m1if.m1if03.trains_customers.filters;

 

import fr.univlyon1.m1if.m1if03.trains_customers.services.ConnectionManager;

import jakarta.servlet.FilterChain;

import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpFilter;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.core.annotation.Order;

import org.springframework.stereotype.Component;

 

import java.io.IOException;

 

/**

* Filtre d'autorisation, exécuté après le filtre d'authentification.

* Positionne l'attribut de requête "isAdmin" et réserve les URLs /admin/ au client de login "admin".

*/

@Component

@Order(2)

public class AuthorizationFilter extends HttpFilter {

    private static final String ADMIN_LOGIN = "admin";

 

    @Autowired

    ConnectionManager connectionManager;

 

    @Override

    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {

        String url = request.getRequestURI().replace(request.getContextPath(), "");

 

        String login = null;

        if (url.equals("/customers/connect")) {

            // Pendant la connexion, le client n'est pas encore connecté : on prend le login du formulaire

            login = request.getParameter("login");

        } else if (connectionManager.isConnected(request)) {

            login = connectionManager.getCustomerId(request);

        }

        boolean isAdmin = ADMIN_LOGIN.equals(login);

 

        // Attribut disponible pour la suite de la chaîne (contrôleurs, templates)

        request.setAttribute("isAdmin", isAdmin);

 

        if (url.startsWith("/admin/") && !isAdmin) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");

            return;

        }

 

        chain.doFilter(request, response);

    }

}

