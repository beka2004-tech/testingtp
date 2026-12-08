package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.exceptions.NoSuchConnectionException;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.NameNotFoundException;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrôleur pour la recherche d'itinéraire.
 */
@WebServlet(name = "Itinerary", urlPatterns = "/itinerary")
public class ItineraryServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/components/itinerary.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        showView(request, response);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String operation = request.getParameter("operation");
        if ("Rechercher".equals(operation)) {
            search(request, response);
        } else if ("Réserver ce trajet".equals(operation)) {
            List<Travel> itinerary = (List<Travel>) request.getSession().getAttribute("currentItinerary");
            if (itinerary == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Aucun itinéraire en cours.");
                return;
            }
            try {
                for (Travel t : itinerary) {
                    String stationName = t.getDeparture().station().name();
                    t.setWagonNumber(Integer.parseInt(request.getParameter(stationName + "_wagonNumber")));
                    t.setSeatNumber(Integer.parseInt(request.getParameter(stationName + "_seatNumber")));
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de voiture ou de siège incorrect.");
                return;
            }
            response.sendRedirect("passenger?create=true");
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Opération non prise en charge : " + operation);
        }
    }

    private void search(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Geography geography = (Geography) getServletContext().getAttribute("geography");
        try {
            LocalDateTime earliest = LocalDateTime.from(Stop.FORMATTER.parse(
                    request.getParameter("earliestDate") + " " + request.getParameter("earliestTime")));
            List<Travel> itinerary = geography.findConnection(
                    request.getParameter("departureStationName"), request.getParameter("arrivalStationName"), earliest);
            request.getSession().setAttribute("currentItinerary", itinerary);
            request.setAttribute("itinerary", itinerary);
        } catch (NoSuchConnectionException e) {
            request.setAttribute("errorMessage", e.getMessage());
        } catch (NameNotFoundException | DateTimeException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        showView(request, response);
    }

    private void showView(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Geography geography = (Geography) getServletContext().getAttribute("geography");
        request.setAttribute("stationNames", geography.getStationNames());
        // sinon problème d'accents avec include
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher(VIEW).include(request, response);
    }
}
