package fr.univlyon1.m1if.m1if03.base.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtre d'autorisation : renvoie 403 si le client n'est pas admin.
 */
public class AdminFilter extends HttpFilter {
    private static final String ADMIN_LOGIN = "admin";

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session != null && ADMIN_LOGIN.equals(session.getAttribute("login"))) {
            chain.doFilter(request, response);
            return;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Cette page est réservée à l'administrateur.");
    }
}
