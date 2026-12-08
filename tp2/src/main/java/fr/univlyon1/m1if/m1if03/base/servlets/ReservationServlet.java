package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Customer;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Passenger;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Reservation;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.daos.CustomerDao;
import fr.univlyon1.m1if.m1if03.base.daos.PassengerDao;
import fr.univlyon1.m1if.m1if03.base.daos.ReservationDao;
import fr.univlyon1.m1if.m1if03.base.exceptions.AlreadyOccupiedSeatException;
import fr.univlyon1.m1if.m1if03.base.exceptions.IncompleteReservationException;
import fr.univlyon1.m1if.m1if03.base.exceptions.MissingParameterException;
import fr.univlyon1.m1if.m1if03.base.exceptions.ReservationAlreadyStartedException;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.naming.InvalidNameException;
import javax.naming.NameAlreadyBoundException;
import javax.naming.NameNotFoundException;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Contrôleur des réservations (affichage, création, ajout de trajet, modif du passager).
 */
@WebServlet(name = "ReservationList", urlPatterns = {"/reservation", "/reservations", "/mesreservations", "/passenger", "/add-travel"})
public class ReservationServlet extends HttpServlet {
    private ReservationDao reservations;
    private PassengerDao passengers;
    private CustomerDao customers;

    @Override
    @SuppressWarnings("unchecked")
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        ServletContext context = config.getServletContext();
        reservations = (ReservationDao) context.getAttribute("reservations");
        passengers = (PassengerDao) context.getAttribute("passengers");
        customers = (CustomerDao) context.getAttribute("customers");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        switch (request.getServletPath()) {
            case "/reservations" -> {
                // cache par date
                long lastModified = reservations.getLastModified();
                long ifModifiedSince = request.getDateHeader("If-Modified-Since");
                if (ifModifiedSince != -1 && lastModified <= ifModifiedSince) {
                    response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
                    return;
                }
                response.setDateHeader("Last-Modified", lastModified);
                response.setHeader("Cache-Control", "no-cache");
                showList(request, response, reservations.findAll());
            }
            case "/mesreservations" -> {
                String login = (String) request.getSession().getAttribute("login");
                showList(request, response, reservations.findByCustomer(login));
            }
            case "/passenger" -> showPassengerForm(request, response);
            case "/add-travel" -> {
                request.setAttribute("stationNames", getGeography().getStationNames());
                request.setAttribute("resaId", request.getParameter("resaId"));
                include(request, response, "add-travel.jsp");
            }
            default -> showReservation(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response, Collection<Reservation> list)
            throws IOException, ServletException {
        Map<String, Passenger> passengerMap = new HashMap<>();
        for (Reservation resa : list) {
            try {
                passengerMap.put(resa.getPassengerContact(), passengers.findOne(resa.getPassengerContact()));
            } catch (NameNotFoundException ignored) { }
        }
        request.setAttribute("reservationList", list);
        request.setAttribute("passengerMap", passengerMap);
        include(request, response, "reservations.jsp");
    }

    private void showReservation(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Reservation resa = getReservation(Long.parseLong(request.getParameter("id")));
            List<String> travels = new ArrayList<>();
            for (Travel travel : resa.getTravels()) {
                travels.add(travel.toString(getGeography().getTrainByNumber(travel.getTrainNb())));
            }
            request.setAttribute("reservation", resa);
            request.setAttribute("passenger", passengers.findOne(resa.getPassengerContact()));
            request.setAttribute("price", resa.getPrice(getGeography()));
            request.setAttribute("travels", travels);
            include(request, response, "reservation.jsp");
        } catch (NameNotFoundException | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private void showPassengerForm(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String passengerId = request.getParameter("passengerId");
        if (passengerId != null && !passengerId.isEmpty()) {
            try {
                request.setAttribute("passenger", passengers.findOne(passengerId));
            } catch (NameNotFoundException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                return;
            }
        }
        request.setAttribute("create", "true".equals(request.getParameter("create")));
        request.setAttribute("resaId", request.getParameter("resaId"));
        include(request, response, "passenger.jsp");
    }

    private void include(HttpServletRequest request, HttpServletResponse response, String view) throws IOException, ServletException {
        // sinon problème d'accents avec include
        response.setContentType("text/html;charset=UTF-8");
        request.getRequestDispatcher("/WEB-INF/components/" + view).include(request, response);
    }

    private Geography getGeography() {
        return (Geography) getServletContext().getAttribute("geography");
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            switch (request.getParameter("operation")) {
                case "Créer" -> {
                    Customer customer = getCustomer((String) request.getSession().getAttribute("login"));
                    try {
                        if (request.getParameter("passengerFirstName") == null ||
                                request.getParameter("passengerLastName") == null ||
                                request.getParameter("passengerContact") == null ||
                                request.getParameter("passengerContact").isEmpty()) {
                            throw new MissingParameterException("Paramètres de la réservation insuffisamment spécifiés.");
                        }
                        Passenger passenger = createPassenger(
                                request.getParameter("passengerFirstName"),
                                request.getParameter("passengerLastName"),
                                request.getParameter("passengerContact"));

                        List<Travel> itinerary = Optional.ofNullable(
                                (List<Travel>) request.getSession().getAttribute("currentItinerary")
                        ).orElseGet(ArrayList::new);
                        for(Travel t: itinerary) {
                            if(t.getWagonNumber() == -1 || t.getSeatNumber() == -1) {
                                throw new IncompleteReservationException("Les trajets de cette réservation ne sont pas complets.");
                            }
                            Train train = getGeography().getTrainByNumber(t.getTrainNb());
                            if(train.getWagon(t.getWagonNumber()).booked().get(t.getSeatNumber())) {
                                throw new AlreadyOccupiedSeatException("Le siège numéro " + t.getSeatNumber() +
                                        " de la voiture " + t.getWagonNumber() +
                                        " du train " + t.getTrainNb() +
                                        " est déjà réservé.");
                            }
                        }
                        List<Travel> travelList = request.getSession().getAttribute("currentItinerary") == null ?
                                new ArrayList<>() : (List<Travel>) request.getSession().getAttribute("currentItinerary");
                        Reservation resa = createReservation(customer, passenger, travelList);
                        request.getSession().removeAttribute("currentItinerary");
                        response.sendRedirect("reservation?id=" + resa.getId());
                    } catch (NameAlreadyBoundException e) {
                        try {
                            Passenger passenger = updatePassenger(
                                    request.getParameter("passengerFirstName"),
                                    request.getParameter("passengerLastName"),
                                    request.getParameter("passengerContact"));
                            Reservation resa = createReservation(customer, passenger, new ArrayList<>());
                            response.sendRedirect("reservation?id=" + resa.getId());
                        } catch (InvalidNameException ignored) {}
                    } catch (MissingParameterException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                    }
                }
                case "Ajouter ce trajet" -> addTravel(request, response);
                case "Modifier le passager" -> {
                    try {
                        if (request.getParameter("id") == null ||
                                request.getParameter("passengerFirstName") == null ||
                                request.getParameter("passengerLastName") == null) {
                            throw new MissingParameterException("Paramètres de la réservation insuffisamment spécifiés.");
                        }
                        try {
                            Long reservationId = Long.parseLong(request.getParameter("id"));
                            Reservation resa = getReservation(reservationId);

                            Passenger passenger = updatePassenger(
                                    request.getParameter("passengerFirstName"),
                                    request.getParameter("passengerLastName"),
                                    resa.getPassengerContact());
                            updateReservationPassenger(resa, passenger);
                            reservations.update(resa.getId(), resa);
                            response.sendRedirect("reservation?id=" + resa.getId());
                        } catch (InvalidNameException | IncompleteReservationException ignored) {}
                    } catch (MissingParameterException | NumberFormatException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                    } catch (ReservationAlreadyStartedException e) {
                        response.sendError(HttpServletResponse.SC_PRECONDITION_FAILED, e.getMessage());
                    }
                }
                //TODO mettre à jour la liste de trajets "en bloc"
                default -> throw new UnsupportedOperationException("Opération à réaliser non prise en charge.");
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage() + "\n\n" + Arrays.toString(e.getStackTrace()));
        }
    }

    private void addTravel(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException, MissingParameterException {
        if (request.getParameter("id") == null ||
                request.getParameter("departureDate") == null ||
                request.getParameter("arrivalDate") == null ||
                request.getParameter("departureTime") == null ||
                request.getParameter("arrivalTime") == null ||
                request.getParameter("departureStation") == null ||
                request.getParameter("arrivalStation") == null ||
                request.getParameter("trainNumber") == null ||
                request.getParameter("wagonNumber") == null ||
                request.getParameter("seatNumber") == null) {
            throw new MissingParameterException("Paramètres de la réservation insuffisamment spécifiés.");
        }
        try {
            Station departureStation = getGeography().getStationByName(request.getParameter("departureStation"));
            LocalDateTime departureDateTime = parseDateAndTime(request.getParameter("departureDate"), request.getParameter("departureTime"));
            Stop departureStop = new Stop(departureStation, departureDateTime);

            Station arrivalStation = getGeography().getStationByName(request.getParameter("arrivalStation"));
            LocalDateTime arrivalDateTime = parseDateAndTime(request.getParameter("arrivalDate"), request.getParameter("arrivalTime"));
            Stop arrivalStop = new Stop(arrivalStation, arrivalDateTime);

            Train train = getGeography().getTrainByNumber(request.getParameter("trainNumber"));

            boolean startReached = false;
            boolean endReached = false;
            List<Stop> itinerary = new ArrayList<>(train.getTimeTable().getAllStops());
            // Iterating over the original list to avoid modification of a list while it is walked through by the for loop
            // (throws ConcurrentModificationException)
            for(Stop stop: train.getTimeTable().getAllStops()) {
                if(stop.equals(departureStop)) {
                    startReached = true;
                }
                if(!startReached || endReached) {
                    itinerary.remove(stop);
                }
                if(stop.equals(arrivalStop)) {
                    endReached = true;
                }
            }
            if(itinerary.isEmpty() || itinerary.size() < 2) {
                throw new IllegalArgumentException("Le train " + train.getTrainNb() + " n'effectue pas les arrêts demandés.");
            }
            Travel travel = new Travel(train.getTrainNb(), itinerary.getFirst(), itinerary.getLast());

            int wagonNumber = Integer.parseInt(request.getParameter("wagonNumber"));
            int seatNumber = Integer.parseInt(request.getParameter("seatNumber"));
            travel.setWagonNumber(wagonNumber);
            travel.setSeatNumber(seatNumber);

            Long reservationId = Long.parseLong(request.getParameter("id"));
            Reservation reservation = getReservation(reservationId);
            reservation.getTravels().add(travel);
            reservations.update(reservation.getId(), reservation);

            response.sendRedirect("reservation?id=" + reservation.getId());
        } catch (NameNotFoundException | DateTimeException | IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    // //////// Méthodes utilitaires liées aux réservations /////////

    /**
     * Pour les clients : création d'une réservation.
     * @param customer le client qui crée la réservation
     * @param passenger le passager qui voyage avec la réservation
     * @param travels la liste de trajets de la réservation
     * @return Une instance de <code>Reservation</code> persistée en base
     * @throws IncompleteReservationException si au moins un trajet ne comporte pas un numéro de voiture et de siège
     */
    public Reservation createReservation(Customer customer, Passenger passenger, List<Travel> travels)
            throws IncompleteReservationException, NameAlreadyBoundException {
        for(Travel t: travels) {
            if(t.getWagonNumber() < 0 || t.getSeatNumber() < 0) {
                throw new IncompleteReservationException("Les trajets de cette réservation ne sont pas complets.");
            }
        }

        Reservation reservation = new Reservation(customer.getLogin(), passenger.getContact(), travels);
        try {
            createPassenger(passenger.getFirstName(), passenger.getLastName(), passenger.getContact());
        } catch (NameAlreadyBoundException ignored) {}
        reservations.add(reservation);
        return reservation;
    }

    /**
     * Pour les clients : mise à jour du passager d'une réservation.
     * Modifie le passager dans une instance de <code>Reservation</code> existante &rarr; la réservation conserve le même ID.
     * @param reservation La réservation à mettre à jour
     * @param passenger le passager à remplacer dans la réservation
     * @throws ReservationAlreadyStartedException si l'un des trajets est en cours ou terminé
     */
    public void updateReservationPassenger(Reservation reservation, Passenger passenger)
            throws ReservationAlreadyStartedException {
        if(isReservationStarted(reservation)) {
            throw new ReservationAlreadyStartedException("Il est trop tard pour modifier cette réservation.");
        }
        reservation.setPassengerContact(passenger.getContact());
    }

    /**
     * Pour les clients : mise à jour de la liste de trajets d'une réservation.
     * Crée une nouvelle réservation, supprime l'ancienne et ajoute la nouvelle &rarr; <strong>l'ID de la réservation change</strong>.
     * @param reservation La réservation à mettre à jour
     * @param travels la liste de trajet à substituer à l'existante
     * @throws ReservationAlreadyStartedException si l'un des trajets est en cours ou terminé
     * @throws IncompleteReservationException si l'un des trajets n'a pas de numéro de voiture ou de siège
     */
    private void updateReservationTravels(Reservation reservation, List<Travel> travels)
            throws ReservationAlreadyStartedException, IncompleteReservationException {
        for(Travel t: travels) {
            if(t.getWagonNumber() < 0 || t.getSeatNumber() < 0) {
                throw new IncompleteReservationException("Les trajets de cette réservation ne sont pas complets.");
            }
        }

        if(!reservation.getTravels().getFirst().getDeparture().dateTime().isBefore(LocalDateTime.now())) {
            throw new ReservationAlreadyStartedException("Il est trop tard pour modifier cette réservation.");
        }
        try {
            Reservation oldResa = reservations.findOne(reservation.getId());
            reservations.deleteById(oldResa.getId());
            Reservation newResa = new Reservation(reservation.getCreatorLogin(), reservation.getPassengerContact(), travels);
            reservations.add(newResa);
        } catch (Exception e) {
            throw new IncompleteReservationException(e.getMessage());
        }
    }

    /**
     * Pour les clients et les passagers : renvoie une réservation.
     * @param resaId l'ID de la réservation à rechercher
     * @return une instance de <code>Reservation</code> si la réservation a été persistée, ou <code>null</code> sinon
     */
    private Reservation getReservation(Long resaId) throws IllegalArgumentException {
        try {
            return reservations.findOne(resaId);
        } catch (Exception e) {
            throw new IllegalArgumentException("Pas de réservation avec le numéro " + resaId + ".");
        }
    }

    /**
     * Pour les clients : suppression d'une réservation.
     * @param reservation La réservation à supprimer
     * @throws ReservationAlreadyStartedException si l'un des trajets est en cours ou terminé
     */
    private void deleteReservation(Reservation reservation) throws ReservationAlreadyStartedException {
        if(!reservation.getTravels().getFirst().getDeparture().dateTime().isBefore(LocalDateTime.now())) {
            throw new ReservationAlreadyStartedException("Il est trop tard pour supprimer cette réservation.");
        }
        try {
            reservations.deleteById(reservation.getId());
        } catch (Exception ignored) {}
    }

    /**
     * Pour les clients et les passagers : permet de savoir si une réservation est en cours.
     * @param reservation La réservation à tester
     * @return Un booléen qui indique si l'un des trajets a déjà commencé
     */
    private boolean isReservationStarted(Reservation reservation) throws IncompleteReservationException {
        if(reservation.getTravels() == null ||
                reservation.getTravels().isEmpty() ||
                reservation.getTravels().getFirst().getDeparture() == null ||
                reservation.getTravels().getFirst().getDeparture().dateTime() == null) {
            return false;
        }
        return !reservation.getTravels().getFirst().getDeparture().dateTime().isBefore(LocalDateTime.now());
    }

    /**
     * Pour les clients : choisir une voiture et un siège dans l'un des trajets d'une réservation.
     * @param reservation La réservation à modifier
     * @param travelIndex l'index du trajet dans lequel on veut choisir la voiture et le siège
     * @param wagonNumber le numéro de voiture choisi
     * @param seatNumber le numéro de siège choisi
     * @throws IllegalArgumentException si l'un des paramètres est incorrect ou si le siège est déjà réservé
     */
    private void selectWagonAndSeat(Reservation reservation, int travelIndex, int wagonNumber, int seatNumber)
            throws IllegalArgumentException {
        if(reservation.getTravels() == null || reservation.getTravels().size() <= travelIndex) {
            throw new IllegalArgumentException("La mise à jour de la réservation n'est pas possible avec les paramètres indiqués.");
        }
        Train train;
        try {
            train = getGeography().getTrainByNumber(reservation.getTravels().get(travelIndex).getTrainNb());
        } catch (NameNotFoundException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
        if(train.getWagon(wagonNumber) == null ||
                train.getWagon(wagonNumber).capacity() <= seatNumber ||
                train.getWagon(wagonNumber).booked().get(seatNumber) // seat already booked
        ) {
            throw new IllegalArgumentException("La mise à jour de la réservation n'est pas possible avec les paramètres indiqués.");
        }

        Travel oldTravel = reservation.getTravels().get(travelIndex);
        Travel newTravel = new Travel(oldTravel.getTrainNb(), oldTravel.getDeparture(), oldTravel.getArrival(),
                wagonNumber, seatNumber);

        List<Travel> newList = new ArrayList<>();
        for(int i = 0; i < reservation.getTravels().size(); i++) {
            if(i == travelIndex) {
                newList.add(newTravel);
            } else {
                newList.add(reservation.getTravels().get(i));
            } // Best way to avoid IndexOutOfBoundsException...
        }
        updateReservationTravels(reservation, newList);
    }

    /**
     * Pour les administrateurs.
     * @return La liste complète des réservations
     */
    private Collection<Reservation> getAllReservations() {
        return reservations.findAll();
    }

    // //////// Méthodes utilitaires liées aux passagers /////////

    private Passenger getPassenger(String contact) throws InvalidNameException {
        try {
            return passengers.findOne(contact);
        } catch (Exception e) {
            throw new InvalidNameException("Pas de passager enregistré avec cet id.");
        }
    }

    private Passenger createPassenger(String firstName, String lastName, String contact) throws NameAlreadyBoundException {
        Passenger passenger = new Passenger(firstName, lastName, contact);
        passengers.add(passenger);
        return passenger;
    }

    private Passenger updatePassenger(String firstName, String lastName, String contact) throws InvalidNameException {
        Passenger oldPassenger;
        try {
            oldPassenger = passengers.findOne(contact);
        } catch (Exception e) {
            throw new InvalidNameException("Pas de passager enregistré avec cet id.");
        }
        Passenger newPassenger = new Passenger(
                Objects.requireNonNullElse(firstName, oldPassenger.getFirstName()),
                Objects.requireNonNullElse(lastName, oldPassenger.getLastName()),
                contact
        );
        try {
            passengers.update(contact, newPassenger);
        } catch (Exception ignored) {}
        return newPassenger;
    }

    private void updatePassenger(Passenger passenger) throws InvalidNameException {
        Passenger oldPassenger;
        try {
            oldPassenger = passengers.findOne(passenger.getContact());
        } catch (Exception e) {
            throw new InvalidNameException("Pas de passager enregistré avec cet id.");
        }

        Passenger updatedPassenger = new Passenger(
                Objects.requireNonNullElse(passenger.getFirstName(), oldPassenger.getFirstName()),
                Objects.requireNonNullElse(passenger.getLastName(), oldPassenger.getLastName()),
                Objects.requireNonNullElse(passenger.getContact(), oldPassenger.getContact())
        );
        try {
            passengers.delete(oldPassenger);
            passengers.add(updatedPassenger);
        } catch (Exception ignored) {}
    }

    private void deletePassenger(String contact) throws InvalidNameException {
        try {
            passengers.deleteById(contact);
        } catch (Exception e) {
            throw new InvalidNameException("Pas de passager enregistré avec cet id.");
        }
    }

    // //////// Méthodes utilitaires liées aux clients /////////

    private Customer getCustomer(String login) {
        try {
            return customers.findOne(login);
        } catch (Exception e) {
            return null;
        }
    }

    // //////// Méthodes utilitaires liées aux dates / heures /////////

    /**
     * Renvoie un objet de type <code>LocalDateTime</code> correspondant a deux <code>String</code> représentant respectivement la date et l'heure.
     * Le format de chacune des chaînes est une partie du format dans la variable statique <code>Stop.FORMATTER</code>.
     * @param date une date au format "yyyy-MM-dd"
     * @param time une heure au format "HH:mm"
     * @return une instance de <code>LocalDateTime</code> correspondant aux paramètres d'entrée
     * @throws IllegalArgumentException si le format des paramètres ne correspond pas au format attendu
     */
    private LocalDateTime parseDateAndTime(String date, String time) throws IllegalArgumentException {
        try {
            return LocalDateTime.from(Stop.FORMATTER.parse(date + " " + time));
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Les paramètres " + date + " " + time + " ne correspondent pas à une date et une heure valables.");
        }
    }
}
