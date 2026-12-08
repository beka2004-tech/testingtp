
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

* Filtre d'authentification.

* Laisse passer sans authentification : la page d'accueil, le répertoire css,

* la méthode de connexion et la méthode qui dit bonjour.

* Toutes les autres requêtes nécessitent un client connecté.

*/

@Component

@Order(1)

public class AuthenticationFilter extends HttpFilter {

    @Autowired

    ConnectionManager connectionManager;

 

    @Override

    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {

        // Fin de l'URL, indépendante du contexte de déploiement (/v2...)

        String url = request.getRequestURI().replace(request.getContextPath(), "");

 

        boolean isPublic = url.isEmpty()

                || url.equals("/")

                || url.equals("/index.html")

                || url.startsWith("/css/")

                || url.equals("/customers/connect")

                || url.startsWith("/customers/hello");

 

        if (isPublic || connectionManager.isConnected(request)) {

            chain.doFilter(request, response);

            return;

        }

 

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Vous devez vous connecter pour accéder au site.");

    }

}

