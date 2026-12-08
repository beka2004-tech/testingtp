package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.daos.CustomerDao;
import fr.univlyon1.m1if.m1if03.base.daos.PassengerDao;
import fr.univlyon1.m1if.m1if03.base.daos.ReservationDao;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

/**
 * Initialise les objets partagés (DAOs, Geography) au démarrage de l'appli.
 */
@WebServlet(name = "Init", urlPatterns = "/init", loadOnStartup = 1)
public class Init extends HttpServlet {
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        ServletContext context = config.getServletContext();

        // DAOs
        context.setAttribute("customers", new CustomerDao());
        context.setAttribute("passengers", new PassengerDao());
        context.setAttribute("reservations", new ReservationDao());

        // une seule Geography pour toute l'appli
        context.setAttribute("geography", new Geography());

        // Pour permettre aux JSP d'y accéder, car les variables statiques ne sont pas accessibles en EL
        context.setAttribute("formatter", Stop.FRENCH_FORMATTER);
    }
}
