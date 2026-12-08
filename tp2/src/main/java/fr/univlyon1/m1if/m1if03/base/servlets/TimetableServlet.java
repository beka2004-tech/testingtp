package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.NameNotFoundException;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Contrôleur pour la consultation des horaires (par gare ou par train).
 */
@WebServlet(name = "Timetable", urlPatterns = "/timetable")
public class TimetableServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/components/timetable.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Geography geography = (Geography) getServletContext().getAttribute("geography");
        HttpSession session = request.getSession();
        try {
            String stationName = request.getParameter("stationName");
            if (stationName != null && !stationName.isEmpty()) {
                request.setAttribute("station", geography.getStationByName(stationName));
                request.setAttribute("stationStops", getStopsAtStation(geography, stationName));
            }

            String trainNb = request.getParameter("trainNb");
            if (trainNb != null && !trainNb.isEmpty()) {
                Train train = geography.getTrainByNumber(trainNb);
                List<Stop> stops = train.getTimeTable().getAllStops();

                // choix du départ
                if (request.getParameter("departureStation") != null && request.getParameter("departureDateTime") != null) {
                    session.removeAttribute("currentItinerary");
                    session.setAttribute("departureStop", findStop(geography, train,
                            request.getParameter("departureStation"), request.getParameter("departureDateTime")));
                }

                // choix de l'arrivée -> on crée le trajet
                Stop departureStop = (Stop) session.getAttribute("departureStop");
                if (departureStop != null && request.getParameter("arrivalStation") != null &&
                        request.getParameter("arrivalDateTime") != null) {
                    Stop arrivalStop = findStop(geography, train,
                            request.getParameter("arrivalStation"), request.getParameter("arrivalDateTime"));
                    List<Travel> itinerary = new ArrayList<>();
                    itinerary.add(new Travel(train.getTrainNb(), departureStop, arrivalStop));
                    session.setAttribute("currentItinerary", itinerary);
                    session.removeAttribute("departureStop");
                    response.sendRedirect("passenger?create=true");
                    return;
                }

                // -1 si pas de départ choisi
                int departureIndex = departureStop == null ? -1 : stops.indexOf(departureStop);
                request.setAttribute("train", train);
                request.setAttribute("trainStops", stops);
                request.setAttribute("departureIndex", departureIndex);
            }
        } catch (NameNotFoundException | DateTimeException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        request.setAttribute("stationNames", geography.getStationNames());
        request.setAttribute("trainNumbers", geography.getTrainNumbers());
        request.setAttribute("isoFormatter", Stop.FORMATTER);
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher(VIEW).include(request, response);
    }

    // un trajet par passage en gare, jusqu'au terminus
    private List<Travel> getStopsAtStation(Geography geography, String stationName) throws NameNotFoundException {
        Station station = geography.getStationByName(stationName);
        List<Travel> result = new ArrayList<>();
        List<String> trainNumbers = geography.getTrainsByStation(stationName);
        if (trainNumbers == null) {
            return result;
        }
        for (String trainNb : trainNumbers) {
            Train train = geography.getTrainByNumber(trainNb);
            Stop terminus = train.getTimeTable().getAllStops().getLast();
            for (Stop stop : train.getTimeTable().getStopsAt(station)) {
                result.add(new Travel(trainNb, stop, terminus));
            }
        }
        return result;
    }

    private Stop findStop(Geography geography, Train train, String stationName, String dateTime) throws NameNotFoundException {
        Station station = geography.getStationByName(stationName);
        LocalDateTime date = LocalDateTime.from(Stop.FORMATTER.parse(dateTime));
        return train.getTimeTable().getStopAtAfter(date, station);
    }
}
