package fr.univlyon1.m1if.m1if03.base.utils;

import fr.univlyon1.m1if.m1if03.base.classses.reservation.Customer;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Passenger;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Reservation;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.model.Geography;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.exceptions.FullTrainException;
import fr.univlyon1.m1if.m1if03.base.exceptions.NoSuchConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.NameNotFoundException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Classe utilitaire de génération de données pour les tests.
 */
public class DataGenerator {
    private static final Logger logger = LoggerFactory.getLogger(DataGenerator.class);

    static String[] customerNames = {"Lumineau", "Medini", "Tabard", "Hacid", "Coquery"};
    static String[] passengerFirstnames = {"Luka", "Katia", "Leon", "Bastien", "Anes", "Tom", "Manal", "Mohammed Amine", "Hatim", "Erwan", "Lucas", "Augustin"};

    public static final Station[] stations = {
            new Station("Paris", "Paris", "France"),
            new Station("Lyon", "Lyon", "France"),
            new Station("Grenoble", "Grenoble", "France"),
            new Station("Strasbourg", "Strasbourg", "France"),
            new Station("Marseille", "Marseille", "France"),
            new Station( "Naouk-Port", "Port Naouk", "Chépaoù")
    };
    public static final Train[] trains = {
            new Train("TGV-1"),
            new Train("TGV-2"),
            new Train("THALYS-1"),
            new Train("EUROSTAR-1"),
            new Train("TER-1"),
            new Train("TER-2")
    };

    /**
     * Génère un tableau de clients.
     * @return un tableau de clients dont la taille est celle du tableau de noms de clients (en dur dans le code)
     */
    public static Customer[] generateCustomers() {
        Customer[] customers = new Customer[customerNames.length];
        for (int i = 0; i < customerNames.length; i++) {
            customers[i] = new Customer("cstmr-" + i, customerNames[i]);
            logger.info("Created user {} with name {}", customers[i].getLogin(), customers[i].getName());
        }
        return customers;
    }

    /**
     * Génère un tableau de passagers.
     * @return un tableau de passager dont la taille est celle du tableau de prénoms de passagers (en dur dans le code)
     */
    public static Passenger[] generatePassengers() {
        Passenger[] passengers = new Passenger[passengerFirstnames.length];
        for (int i = 0; i < passengerFirstnames.length; i++) {
            String name = generateName(6);
            passengers[i] = new Passenger(passengerFirstnames[i], name, passengerFirstnames[i] + "." + name + "@univ-lyon1.fr");
            logger.info("Created passenger {}", passengers[i].toString());
        }
        return passengers;
    }

    /**
     * Génère un tableau de <code>MAX_RESAS</code> réservations... ou pas.
     * Prend des noms de gares au hasard et cherche s'il est possible d'établir une connexion entre les 2, pour chaque itération.
     * Si oui, recrée les trajets avec des numéros de voitures et de sièges et renvoie un tableau de trajets, sinon null.
     * @param geography une instance de <code>Geography</code> préalablement initialisée
     * @param customers un tableau de clients préalablement initialisé
     * @param passengers un tableau de passagers préalablement initialisé
     * @return un tableau de réservations
     */
    public static Reservation[] generateReservations(Geography geography, Customer[] customers, Passenger[] passengers, int numberOfResas) {
        String[] stations = geography.getStationNames();
        Reservation[] reservations = new Reservation[numberOfResas];
        List<Travel> possibleTravels;
        while(true) {
            try {
                String departure = stations[(int) (stations.length * Math.random())];
                String arrival = stations[(int) (stations.length * Math.random())];
                possibleTravels = geography.findConnection(departure, arrival, LocalDateTime.from(Stop.FORMATTER.parse("2026-08-31 06:00")));
                break;
            } catch (NameNotFoundException ignored) {
            } catch (NoSuchConnectionException e) {
                logger.error("Tentative reservation failed: {}", e.getMessage());
            }
        }
        for(int i=0; i < numberOfResas; i++) {
            try {
                List<Travel> reservableTravels = Reservation.createReservableTravels(possibleTravels);
                reservations[i] = createReservation(customers[i% customers.length], passengers[i% passengers.length], reservableTravels);
                logger.info("\nSuccess for reservation {}: {}", i, reservations[i].toString());
            } catch (FullTrainException e) {
                logger.error("Error for reservation {}: {}", i, e.getMessage());
                reservations[i] = null;
            }
        }
        return reservations;
    }

    /**
     * Génère une suite aléatoire de lettres de longueur donnée, dont la première est en majuscules.
     * Utilité : générer un nom de personne fictif.
     * @param length la longueur de la chaîne
     * @return une <code>String</code> contenant la suite de caractères choisis aléatoirement
     */
    private static String generateName(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i=0; i<length; i++) {
            int rnd = (int) (26 * Math.random());
            if(i == 0) {
                sb.append((char)((int) 'A' + rnd));
            } else {
                sb.append((char)((int) 'a' + rnd));
            }
        }
        return sb.toString();
    }

    /**
     * Génère une suite aléatoire de chiffres de longueur donnée.
     * Utilité : générer un numéro de téléphone fictif.
     * @param length la longueur de la chaîne
     * @return une <code>String</code> contenant la suite de caractères choisis aléatoirement
     */
    private static String generateNumber(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i=0; i<length; i++) {
            int rnd = (int) (10 * Math.random());
            sb.append((char)((int) '0' + rnd));
        }
        return sb.toString();
    }

    /**
     * Crée et renvoie une réservation en bloquant effectivement les sièges réservés sur les base des trajets.
     *
     * @param customer          le créateur de la réservation
     * @param passenger         le passager de la réservation
     * @param reservableTravels la liste de trajets <strong>réservables</strong> de la réservation
     * @return une instance de <code>Reservation</code> complète
     */
    public static Reservation createReservation(Customer customer, Passenger passenger, List<Travel> reservableTravels) {
        for (Travel t : reservableTravels) {
            boolean bookedSeat = t.getTrain().getWagon(t.getWagonNumber()).booked().get(t.getSeatNumber());
            bookedSeat = true;
        }
        List<Travel> reservableTravelDtos = reservableTravels.stream()
                .map(t -> new Travel(
                        t.getTrain(),
                        new Stop(t.getDeparture().station(), t.getDeparture().dateTime()),
                        new Stop(t.getArrival().station(), t.getArrival().dateTime()),
                        t.getWagonNumber(), t.getSeatNumber()))
                .toList();
        return new Reservation(customer, passenger, reservableTravelDtos);
    }
}
