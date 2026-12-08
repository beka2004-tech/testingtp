package fr.univlyon1.m1if.m1if03.base.model;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.classses.reservation.Travel;
import fr.univlyon1.m1if.m1if03.base.exceptions.NoSuchConnectionException;
import fr.univlyon1.m1if.m1if03.base.utils.CsvReader;
import fr.univlyon1.m1if.m1if03.base.utils.SortedLinkedList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.NameNotFoundException;
import java.io.BufferedReader;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Classe utilitaire qui initialise les données de l'application, et permet de faire une recherche d'itinéraire entre 2 gares.
 * Techniquement, elle :<ul>
 * <li>Peuple les collections avec les données des gares et des trains des fichiers CSV dans le répertoire <code>resources</code></li>
 * <li>Lit également des données sur les arrêts des trains,
 * et les dispatche dans les collections pour créer les horaires des trains et des "connexions" entre les gares et les base</li>
 * <li>Réalise les opérations en lien avec la "carte" des gares desservies (pour l'instant, uniquement la recherche d'itinéraire)</li>
 * </ul>
 */
public class Geography {
    private final Logger logger = LoggerFactory.getLogger(Geography.class);

    // Séparateur dans les fichiers CSV
    private static final String COMMA_DELIMITER = ",";
    // Calcul un peu compliqué destiné à décaler les horaires dans le CSV
    // pour qu'il y ait des réservations déjà passées et d'autres à venir.
    private static final Long OFFSET = Duration.between(
            LocalDateTime.from(Stop.FORMATTER.parse("2026-08-31 00:00")),
            LocalDateTime.now()
            ).toDays() - 1L;

    private final Map<String, Station> stations;
    private final Map<String, Train> trains;
    /**
     * Techniquement inutile. Joue le rôle d'un index qui améliore la performance des requêtes.
     */
    private final Map<String, List<String>> stationsAndTrains = new HashMap<>();

    /**
     * Instancie des collections vides et les peuple.
     */
    public Geography() {
        this.stations = new HashMap<>();
        this.trains = new HashMap<>();
        readStations();
        readTrains();
        readStops();
    }

    /**
     * Méthode principale de la classe, qui permet de déterminer un ensemble de trajets en train.
     * @param departureStationName le nom de la gare de départ
     * @param arrivalStationName le nom de la gare d'arrivée
     * @param earliestDateTime la date et l'heure à partir desquelles rechercher des trajets
     * @return une liste de trajets qui s'enchaînent entre le départ et l'arrivée
     * @throws NameNotFoundException si le nom de l'une des gares ne correspond pas à une gare connue
     * @throws NoSuchConnectionException si aucun enchaînement de trajet entre les gares de départ et d'arrivée n'a été trouvé
     */
    public List<Travel> findConnection(String departureStationName, String arrivalStationName, LocalDateTime earliestDateTime)
            throws NameNotFoundException, NoSuchConnectionException {
        logger.info("Searching travel from {} to {} after {}...", departureStationName, arrivalStationName, earliestDateTime.format(Stop.FORMATTER));

        List<Travel> result = new ArrayList<>();

        Train train;
        Stop departureStop;
        Stop arrivalStop;
        Station departureStation = stations.get(departureStationName);
        Station arrivalStation = stations.get(arrivalStationName);
        if(departureStation == null || arrivalStation == null) {
            throw  new NameNotFoundException("L'une des gares " + departureStationName + " ou " + arrivalStationName + " n'existe pas.");
        }

        for (String trainNumber : stationsAndTrains.get(departureStationName)) {
            train = trains.get(trainNumber);
            departureStop = train.getTimeTable().getStopAtAfter(earliestDateTime, departureStation);
            if(departureStop == null) {
                continue;
            }
            arrivalStop = train.getTimeTable().getStopAtAfter(departureStop, arrivalStation);

            if (arrivalStop != null && !departureStop.station().equals(arrivalStop.station())) {
                Travel travel = new Travel(train.getTrainNb(), departureStop, arrivalStop);
                logger.info("Found travel from {} to {}:", departureStationName, arrivalStationName);
                logger.info("{}\n", travel);
                result.add(travel);
                return result;
            }

            // Else, recursively search for travel with intermediate stop
            List<Stop> nextStops = train.getTimeTable().getAllStops().stream()
                    .dropWhile(stop -> (!stop.station().name().equals(departureStationName)) ||
                            stop.dateTime().isBefore(earliestDateTime))
                    .skip(1)
                    .dropWhile(stop -> stop.dateTime().isBefore(earliestDateTime))
                    .toList();

            // Else, Look recursively for a connection from any other station...
            for (Stop possibleConnection : nextStops) {
                try {
                    logger.info("Trying with travel from {} to {}:", departureStationName, possibleConnection.station().name());
                    Travel travel = new Travel(train.getTrainNb(), departureStop, possibleConnection);
                    logger.info(travel.toString());

                    List<Travel> followingSteps = findConnection(
                            possibleConnection.station().name(),
                            arrivalStationName,
                            possibleConnection.dateTime().plus(Duration.ofMinutes(10))
                    );
                    // Adding result only if a solution is found
                    result.add(travel);
                    result.addAll(followingSteps);
                    return result;
                } catch (NoSuchConnectionException ignored) {
                    logger.error("Search travel from {} to {} failed.", departureStationName, arrivalStationName);
                }
            }
        }
        logger.error("No travel found from {} to {}.\n", departureStationName, arrivalStationName);
        throw new NoSuchConnectionException("Nous sommes désolés, il est impossible de trouver un itinéraire entre " +
                departureStationName + " et " + arrivalStationName + ".");
    }

    // /////////// Gestion des fichiers de données en CSV ///////////

    /**
     * Lit la liste de gares dans le fichier stations.csv.
     */
    void readStations() {
        try {
            BufferedReader br = CsvReader.readFile("stations.csv");
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(COMMA_DELIMITER);

                String name = fields[0];
                String city = fields[1];
                String country = fields[2];
                addStation(new Station(name, city, country));
                count++;
            }
            logger.info("Finished importing {} stations.", count);
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Lit la liste de base dans le fichier base.csv.
     */
    void readTrains() {
        try {
            BufferedReader br = CsvReader.readFile("trains.csv");
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(COMMA_DELIMITER);

                String trainNumber = fields[0];
                Train train = new Train(trainNumber);

                Arrays.stream(fields[1]
                        .replace("{", "").replace("}", "").split(" "))
                        .filter(item -> !item.isEmpty())
                        .mapToInt(Integer::parseInt)
                        .forEach(train::addFirstClassWagons);
                Arrays.stream(fields[2]
                        .replace("{", "").replace("}", "").split(" "))
                        .filter(item -> !item.isEmpty())
                        .mapToInt(Integer::parseInt)
                        .forEach(train::addSecondClassWagons);

                addTrain(train);
                count++;
            }
            logger.info("Finished importing {} base.", count);
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Lit la liste d'arrêts dans le fichier stops.csv.
     * Enregistre des arrêts à 3 dates séparées d'une semaine, et commençant la veille du jour où l'application est lancée.
     */
    void readStops() {
        DateTimeFormatter connectionFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        try {
            BufferedReader br = CsvReader.readFile("stops.csv");
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                String[] fields = line.split(COMMA_DELIMITER);

                Station station = stations.get(fields[0]);
                Train train = trains.get(fields[1]);
                LocalDateTime dateTime = LocalDateTime.from(connectionFormatter.parse(fields[2]))
                        .plus(Duration.ofDays(OFFSET)); // On rajoute l'offset pour que la liste commence la veille de la date présente
                Stop stop = new Stop(station, dateTime);
                addStop(stop, train);
                count++;
            }
            logger.info("Finished importing {} connections.", count);
            br.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Ajoute ou met à jour une gare.
     * @param station l'instance de la gare à ajouter
     */
    void addStation(Station station) {
        stations.put(station.name(), station);
        stationsAndTrains.computeIfAbsent(station.name(), k -> new SortedLinkedList<>());
    }

    /**
     * Ajoute ou met à jour un train.
     * @param train l'instance du train à ajouter
     */
    public void addTrain(Train train) {
        trains.put(train.getTrainNb(), train);
    }

    /**
     * Ajoute ou met à jour un arrêt d'un train dans une gare.
     * @param stop l'arrêt (gare et date + heure) de l'arrêt
     * @param train le train qui s'arrête dans cette gare
     */
    private void addStop(Stop stop, Train train) {
        train.getTimeTable().addStop(stop);

        // Using train number order to speed up search + add only once
        ((SortedLinkedList<String>) stationsAndTrains.get(stop.station().name())).addOrdered(train.getTrainNb());
    }

    /**
     * Met à jour les différents éléments de stockage à la création d'un arrêt en gare.
     * @param stationName le nom de la gare où a lieu l'arrêt
     * @param trainNumber le numéro du train concerné par l'arrêt
     * @param dateTime la date et l'heure de l'arrêt
     * @throws NameNotFoundException si la gare ou le train n'ont pas été trouvés
     */
    void addConnection(String stationName, String trainNumber, LocalDateTime dateTime) throws NameNotFoundException {
        Station station = stations.get(stationName);
        Train train = trains.get(trainNumber);
        if(station == null || train == null) {
            throw new NameNotFoundException("La gare ou le train n'existe(nt) pas.");
        }
        train.getTimeTable().addStop(new Stop(station, dateTime));

        // Using train number order to speed up search + add only once
        ((SortedLinkedList<String>) stationsAndTrains.get(stationName)).addOrdered(trainNumber);
    }

    /**
     * Renvoie un tableau contenant les numéros de tous les trains.
     * Utile notamment pour les tests et pour l'interface...
     * @return une liste de <code>String</code> dont chaque élément est un numéro de train enregistré dans la collection
     */
    public List<String> getTrainNumbers() {
        return trains.values().stream().map(Train::getTrainNb).toList();
    }

    /**
     * Renvoie un tableau contenant les noms de toutes les gares.
     * Utile notamment pour les tests et pour l'interface...
     * @return une liste de <code>String</code> dont chaque élément est un nom de gare enregistré dans la collection
     */
    public List<String> getStationNames() {
        return stations.values().stream().map(Station::name).toList();
    }

    /**
     * Renvoie la liste des numéros des trains s'arrêtant dans une gare.
     * @param stationName le nom de la gare
     * @return la liste des trains ayant au moins un arrêt dans cette gare
     */
    public List<String> getTrainsByStation(String stationName) {
        return stationsAndTrains.get(stationName);
    }

    /**
     * Permet de récupérer les informations d'un train.
     * Par exemple pour afficher son horaire...
     * @param trainNb le numéro du train recherché
     * @return le train possédant ce numéro
     * @throws NameNotFoundException si le numéro ne correspond à aucun train
     */
    public Train getTrainByNumber(String trainNb) throws NameNotFoundException {
        Train train = trains.get(trainNb);
        if(train == null) {
            throw new NameNotFoundException("Aucun train avec le numéro " + trainNb + ".");
        }
        return train;
    }

    /**
     * Permet de récupérer les informations d'une gare.
     * @param stationName le nom de la gare
     * @return la gare correspondant au nom demandé
     * @throws NameNotFoundException si le nom ne correspond à aucune gare
     */
    public Station getStationByName(String stationName) throws NameNotFoundException {
        Station station = stations.get(stationName);
        if(station == null) {
            throw new NameNotFoundException("Aucune gare avec le nom " + stationName + ".");
        }
        return station;
    }
}
