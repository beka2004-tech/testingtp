package fr.univlyon1.m1if.m1if03.base.classses.train;

import java.util.*;

/**
 * Représente un train sur lequel on peut réserver un trajet.
 */
public class Train {
    private final String trainNb;
    private final TrainType type;
    private final TimeTable timeTable = new TimeTable();
    private final Map<Integer, Wagon> wagons = new HashMap<>();

    /**
     * Constructeur par défaut d'un train.
     * Conçu pour être utilisé avec le fichier CSV fourni : les "numéros" doivent commencer par un nom de type de train et un tiret "-".
     * @param trainNb le numéro du train
     * @throws IllegalArgumentException si le numéro n'est pas correctement formé
     */
    public Train(String trainNb) throws IllegalArgumentException {
        this.trainNb = trainNb;
        //This may throw IllegalArgumentException
        type = TrainType.valueOf(trainNb.split("-")[0]);
    }

    public String getTrainNb() {
        return trainNb;
    }

    /**
     * Renvoie le type du train (TGV, Eurostar, Thalys, TER)?.
     * @return une valeur de l'énumération <code>TrainType</code>, à partir de laquelle on peut calculer un élément du prix
     */
    public TrainType getType() {
        return type;
    }

    /**
     * Renvoie l'horaire complet du train.
     * @return une instance de <code>TimeTable</code> contenant les différents arrêts de ce train
     */
    public TimeTable getTimeTable() {
        return timeTable;
    }

    /**
     * Renvoie la liste de tous les numéros de voitures, dans un ordre aléatoire.
     * Utile pour les tests.
     * @return une <code>List&lt;Integer&gt;</code> contenant la concaténation de tous les numéros de voitures, de 1ère et 2nde classses
     */
    public List<Integer> getWagonNumbers() {
        List<Integer> result = new ArrayList<>(wagons.keySet());
        Collections.shuffle(result);
        return result;
    }

    /**
     * Ajoute une voiture en première classe à ce train.
     * @param number le numéro d'identification du wagon
     */
    public void addFirstClassWagons(int number) {
        wagons.put(number, new FirstClassWagon(number));
    }

    /**
     * Ajoute une voiture en seconde classe à ce train.
     * @param number le numéro d'identification du wagon
     */
    public void addSecondClassWagons(int number) {
        wagons.put(number, new SecondClassWagon(number));
    }

    /**
     * Renvoie la voiture correspondant au numéro spécifié.
     * @param number le numéro d'identification de la voiture
     * @return l'instance de <code>Wagon</code> correspondante
     * @throws IllegalArgumentException si aucune voiture n'a été trouvée avec ce numéro
     */
    public Wagon getWagon(int number) throws IllegalArgumentException {
        if(wagons.containsKey(number)) {
            return wagons.get(number);
        }
        throw new IllegalArgumentException("Le numéro " + number + " ne correspond à aucune voiture dans le train " + trainNb + ".");
    }

    /**
     * Renvoie le taux d'occupation d'une voiture.
     * @param number le numéro de la voiture
     * @return un float indiquant le pourcentage de sièges réservés
     * @throws IllegalArgumentException si le numéro de voiture n'existe pas dans le train
     */
    public float getWagonOccupation(int number) throws IllegalArgumentException {
        Wagon wagon = getWagon(number);
        return (float) wagon.booked().stream().filter(Boolean.TRUE::equals).count() / wagon.capacity();
    }

    public enum TrainType {
        TGV(40f), EUROSTAR(80f), THALYS(60f), TER(5f);

        private final float basePrice;

        TrainType(float basePrice) {
            this.basePrice = basePrice;
        }

        public float getBasePrice() {
            return basePrice;
        }
    }
}
