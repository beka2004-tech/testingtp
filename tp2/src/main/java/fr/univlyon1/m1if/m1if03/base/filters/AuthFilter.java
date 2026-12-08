package fr.univlyon1.m1if.m1if03.base.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtre d'authentification : renvoie 401 si le client n'est pas connecté.
 * Laisse passer la page de connexion, le CSS et le JS.
 */
public class AuthFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Permet de retrouver la fin de l'URL (après l'URL du contexte) -> indépendant de l'URL de déploiement
        String url = request.getRequestURI().replace(request.getContextPath(), "");

        boolean publicResource = url.equals("/") || url.equals("/index.html") ||
                url.startsWith("/css/") || url.startsWith("/js/");
        // formulaire de connexion
        boolean loginRequest = url.equals("/resas") && request.getMethod().equals("POST") &&
                "connexion".equals(request.getParameter("operation"));
        if (publicResource || loginRequest) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("login") != null) {
            chain.doFilter(request, response);
            return;
        }

        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Vous devez vous connecter pour accéder au site.");
    }
}
