package fr.univlyon1.m1if.m1if03.base.servlets;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Customer;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Passenger;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Reservation;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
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
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Cette servlet gère une réservation.
 * Elle permet actuellement certaines modifications de l'état d'une réservation.
 * Elle devra être améliorée...
 */
@WebServlet(name = "ReservationList", value = "/reservation")
public class ReservationServlet extends HttpServlet {
    // Format des dates
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Map<Long, Reservation> reservations = new HashMap<>();
    private final Map<String, Passenger> passengers = new HashMap<>();
    private Map<String, Customer> customers;
    private Geography geography;

    @Override
    @SuppressWarnings("unchecked")
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        ServletContext context = config.getServletContext();
        context.setAttribute("reservations", reservations);
        context.setAttribute("passengers", passengers);
        customers = (Map<String, Customer>) context.getAttribute("customers");
        geography = (Geography) context.getAttribute("geography");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        // L'attribut "reservationId" est nécessaire au fonctionnement de la JSP.
        // Si la requête a été transférée par doPost(), il est déjà positionné ; sinon, on le fait à partir du paramètre "id".
        try {
            if(request.getAttribute("reservationId") == null) {
                request.setAttribute("reservationId", Long.parseLong(request.getParameter("id")));
            }
            request.getRequestDispatcher("reservation.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            switch (request.getParameter("operation")) {
                case "Créer" -> {
                    Customer customer = (Customer) request.getSession().getAttribute("customer");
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

                        Reservation resa = createReservation(customer, passenger, new ArrayList<>());
                        request.setAttribute("reservationId", resa.getId());
                        // Reprend le comportement des requêtes GET
                        doGet(request, response);
                    } catch (NameAlreadyBoundException e) {
                        try {
                            Passenger passenger = updatePassenger(
                                    request.getParameter("passengerFirstName"),
                                    request.getParameter("passengerLastName"),
                                    request.getParameter("passengerContact"));
                            Reservation resa = createReservation(customer, passenger, new ArrayList<>());
                            request.setAttribute("reservationId", resa.getId());
                            // Reprend le comportement des requêtes GET
                            doGet(request, response);
                        } catch (InvalidNameException ignored) {}
                    } catch (MissingParameterException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                    }
                }
                case "Ajouter ce trajet" -> {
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
                        Station departureStation = geography.getStationByName(request.getParameter("departureStation"));
                        LocalDateTime departureDateTime = parseDateAndTime(request.getParameter("departureDate"), request.getParameter("departureTime"));
                        Stop departureStop = new Stop(departureStation, departureDateTime);

                        Station arrivalStation = geography.getStationByName(request.getParameter("arrivalStation"));
                        LocalDateTime arrivalDateTime = parseDateAndTime(request.getParameter("arrivalDate"), request.getParameter("arrivalTime"));
                        Stop arrivalStop = new Stop(arrivalStation, arrivalDateTime);

                        Train train = geography.getTrainByNumber(request.getParameter("trainNumber"));
/*
                        List<Stop> itinerary = train.getTimeTable().getAllStops().stream()
                                .dropWhile(stop -> !departureStop.equals(stop))
                                .<Stop>mapMulti((e, c) -> {
                                    c.accept(e);
                                    if (e.equals(arrivalStop)) {
                                        c.accept(null);
                                    }
                                })
                                .takeWhile(Objects::nonNull)
                                .toList();
*/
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
                        Travel travel = new Travel(train, itinerary.getFirst(), itinerary.getLast());

                        int wagonNumber = Integer.parseInt(request.getParameter("wagonNumber"));
                        int seatNumber = Integer.parseInt(request.getParameter("seatNumber"));
                        travel.setWagonNumber(wagonNumber);
                        travel.setSeatNumber(seatNumber);

                        Long reservationId = Long.parseLong(request.getParameter("id"));
                        Reservation reservation = getReservation(reservationId);
                        reservation.getTravels().add(travel);

                        request.setAttribute("reservationId", reservation.getId());
                        // Reprend le comportement des requêtes GET
                        doGet(request, response);
                    } catch (NameNotFoundException | DateTimeException | IllegalArgumentException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                    }
                }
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
                                    resa.getPassenger().getContact());
                            updateReservationPassenger(resa, passenger);
                            request.setAttribute("reservationId", resa.getId());
                            // Reprend le comportement des requêtes GET
                            doGet(request, response);
                        } catch (InvalidNameException | IncompleteReservationException ignored) {}
                    } catch (MissingParameterException | NumberFormatException e) {
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
                    } catch (ReservationAlreadyStartedException e) {
                        response.sendError(HttpServletResponse.SC_PRECONDITION_FAILED, e.getMessage());
                    }
                }
                //TODO Modifier un trajet, supprimer une réservation...
                default -> throw new UnsupportedOperationException("Opération à réaliser non prise en charge.");
            }
        } catch (Exception e) {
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
            throws IncompleteReservationException {
        for(Travel t: travels) {
            if(t.getWagonNumber() < 0 || t.getSeatNumber() < 0) {
                throw new IncompleteReservationException("Les trajets de cette réservation ne sont pas complets.");
            }
        }

        Reservation reservation = new Reservation(customer, passenger, travels);
        try {
            createPassenger(passenger.getFirstName(), passenger.getLastName(), passenger.getContact());
        } catch (NameAlreadyBoundException ignored) {}
        reservations.put(reservation.getId(), reservation);
        Reservation.incrementCounter();
        return reservation;
    }

    /**
     * Pour les clients : mise à jour du passager d'une réservation.
     * @param reservation La réservation à mettre à jour
     * @param passenger le passager à remplacer dans la réservation
     * @throws ReservationAlreadyStartedException si l'un des trajets est en cours ou terminé
     */
    public void updateReservationPassenger(Reservation reservation, Passenger passenger)
            throws ReservationAlreadyStartedException {
        if(isReservationStarted(reservation)) {
            throw new ReservationAlreadyStartedException("Il est trop tard pour modifier cette réservation.");
        }
        //On met à jour le passager pour toutes les réservations éventuelles.
        reservations.values().stream().filter(r -> r.getPassenger().getContact().equals(passenger.getContact())).forEach(r -> r.setPassenger(passenger));
    }

    /**
     * Pour les clients : mise à jour de la liste de trajets d'une réservation.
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
        Reservation oldResa = reservations.get(reservation.getId());
        reservations.remove(oldResa.getId());
        Reservation newResa = new Reservation(reservation.getCreator(), reservation.getPassenger(), travels);
        reservations.put(oldResa.getId(), newResa);
    }

    /**
     * Pour les clients et les passagers : renvoie une réservation.
     * @param resaId l'ID de la réservation à rechercher
     * @return une instance de <code>Reservation</code> si la réservation a été persistée, ou <code>null</code> sinon
     */
    private Reservation getReservation(Long resaId) throws IllegalArgumentException {
        Reservation reservation = reservations.get(resaId);
        if(reservation == null) {
            throw new IllegalArgumentException("Pas de réservation avec le numéro " + resaId + ".");
        }
        return reservation;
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
        reservations.remove(reservation.getId());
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
        if(reservation.getTravels() == null ||
                reservation.getTravels().size() <= travelIndex ||
                reservation.getTravels().get(travelIndex).getTrain().getWagon(wagonNumber) == null ||
                reservation.getTravels().get(travelIndex).getTrain().getWagon(wagonNumber).capacity() <= seatNumber ||
                reservation.getTravels().get(travelIndex).getTrain().getWagon(wagonNumber).booked().get(seatNumber) // seat already booked
        ) {
            throw new IllegalArgumentException("La mise à jour de la réservation n'est pas possible avec les paramètres indiqués.");
        }

        Travel oldTravel = reservation.getTravels().get(travelIndex);
        Travel newTravel = new Travel(oldTravel.getTrain(), oldTravel.getDeparture(), oldTravel.getArrival(),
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
    private List<Reservation> getAllReservations() {
        return (List<Reservation>) reservations.values();
    }

    // //////// Méthodes utilitaires liées aux passagers /////////

    private Passenger getPassenger(String contact) throws InvalidNameException {
        return Optional.ofNullable(passengers.get(contact)).orElseThrow(
                () -> new InvalidNameException("Pas de passager enregistré avec cet id.")
        );
    }

    private Passenger createPassenger(String firstName, String lastName, String contact) throws NameAlreadyBoundException {
        if(passengers.get(contact) != null) {
            throw new NameAlreadyBoundException("Un passager avec l'id " + contact + " existe déjà.");
        }
        Passenger passenger = new Passenger(firstName, lastName, contact);
        passengers.put(passenger.getContact(), passenger);
        return passenger;
    }

    private Passenger updatePassenger(String firstName, String lastName, String contact) throws InvalidNameException {
        Passenger oldPassenger = Optional.ofNullable(passengers.get(contact)).orElseThrow(
                () -> new InvalidNameException("Pas de passager enregistré avec cet id.")
        );
        passengers.remove(contact);
        Passenger newPassenger = new Passenger(
                Objects.requireNonNullElse(firstName, oldPassenger.getFirstName()),
                Objects.requireNonNullElse(lastName, oldPassenger.getLastName()),
                contact
        );
        passengers.put(contact, newPassenger);
        return newPassenger;
    }

    private void updatePassenger(Passenger passenger) throws InvalidNameException {
        Passenger oldPassenger = Optional.ofNullable(passengers.get(passenger.getContact())).orElseThrow(
                () -> new InvalidNameException("Pas de passager enregistré avec cet id.")
        );

        Passenger updatedPassenger = new Passenger(
                Objects.requireNonNullElse(passenger.getFirstName(), oldPassenger.getFirstName()),
                Objects.requireNonNullElse(passenger.getLastName(), oldPassenger.getLastName()),
                Objects.requireNonNullElse(passenger.getContact(), oldPassenger.getContact())
        );
        passengers.remove(oldPassenger.getContact());
        passengers.put(updatedPassenger.getContact(), updatedPassenger);
    }

    private void deletePassenger(String contact) throws InvalidNameException {
        passengers.remove(Optional.ofNullable(passengers.get(contact).getContact()).orElseThrow(
                () -> new InvalidNameException("Pas de passager enregistré avec cet id.")));
    }

    // //////// Méthodes utilitaires liées aux clients /////////

    private Customer getCustomer(String login) {
        return customers.get(login);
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
            return LocalDateTime.from(FORMATTER.parse(date + " " + time));
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Les paramètres " + date + " " + time + " ne correspondent pas à une date et une heure valables.");
        }
    }
}
