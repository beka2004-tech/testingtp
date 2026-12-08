package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.classses.train.Wagon;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.Objects;

/**
 * Représente un trajet effectué sur un train entre deux gares.
 * Peut être associé à une place dans le train (numéros de voiture et de siège), ou pas.
 * Une réservation peut comporter plusieurs trajets.
 */
public class Travel {
    private final String trainNb;
    private final Stop departure;
    private final Stop arrival;
    private int wagonNumber;
    private int seatNumber;

    /**
     * Constructeur permettant de créer un trajet "incomplet", pour la consultation simple des horaires possibles.
     * <strong>Ne doit pas être utilisé dans une réservation.</strong>
     */
    public Travel(String trainNb, Stop departure, Stop arrival) {
        this(trainNb, departure, arrival, -1, -1);
    }

    /**
     * Constructeur à utiliser pour un trajet "complet", c'est-à-dire pouvant être inclus dans une réservation.
     * @param trainNb     le numéro du train sur lequel est effectué le trajet
     * @param departure   l'arrêt (gare, jour et heure) de départ
     * @param arrival     l'arrêt (gare, jour et heure) d'arrivée
     * @param wagonNumber le numéro de voiture dans laquelle le siège est réservé
     * @param seatNumber  le numéro de siège réservé
     */
    public Travel(String trainNb, Stop departure, Stop arrival, int wagonNumber, int seatNumber) {
        this.trainNb = trainNb;
        this.departure = departure;
        this.arrival = arrival;
        this.wagonNumber = wagonNumber;
        this.seatNumber = seatNumber;
    }

    public String getTrainNb() {
        return trainNb;
    }

    public Stop getDeparture() {
        return departure;
    }

    public Stop getArrival() {
        return arrival;
    }

    public int getWagonNumber() {
        return wagonNumber;
    }

    public void setWagonNumber(int wagonNumber) {
        this.wagonNumber = wagonNumber;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    /**
     * Renvoie la durée du trajet (champ calculé).
     * @return la durée entre le départ et l'arrivée
     */
    public Duration getDuration() {
        return Duration.between(departure.dateTime(), getArrival().dateTime());
    }

    /**
     * Renvoie le prix du trajet (champ calculé).
     * @param train le train sur lequel est effectué le trajet
     * @return le prix du trajet calculé au doigt mouillé en fonction de règles pifométriques qui changent tout le temps
     */
    @SuppressWarnings("checkstyle:MissingSwitchDefault")
    public float getPrice(Train train) {

        float dayCoef = 1f;
        if (departure.dateTime().getDayOfWeek().equals(DayOfWeek.FRIDAY)) {
            dayCoef = 1.333f;
        }
        if (departure.dateTime().getDayOfWeek().equals(DayOfWeek.SATURDAY) || arrival.dateTime().getDayOfWeek().equals(DayOfWeek.SATURDAY)) {
            dayCoef = 1.667f;
        }
        if (arrival.dateTime().getDayOfWeek().equals(DayOfWeek.SUNDAY)) {
            dayCoef = 2f;
        }

        int timeCoef = 1;
        if (departure.dateTime().getHour() >= 8 || arrival.dateTime().getHour() <= 18) {
            timeCoef = 2;
        }

        int typeCoef;
        switch (train.getType()) {
            case Train.TrainType.EUROSTAR, Train.TrainType.THALYS -> typeCoef = 3;
            case Train.TrainType.TGV -> typeCoef = 2;
            default -> typeCoef = 1;
        }

        float classCoef = train.getWagon(wagonNumber).getWagonClass().getPriceCoef();

        float loadCoef = 1f + train.getWagonOccupation(wagonNumber);

        int nbStations = Math.toIntExact(train.getTimeTable().getAllStops().stream().dropWhile(s -> s != departure).takeWhile(s -> s != arrival).count());
        int nbStationsCoef = 1;
        switch (train.getType()) {
            case Train.TrainType.EUROSTAR, Train.TrainType.THALYS -> nbStationsCoef += nbStations / 2;
            case Train.TrainType.TGV -> nbStationsCoef += nbStations / 3;
            case Train.TrainType.TER -> nbStationsCoef += nbStations / 10;
        }

        float durationCoef = getDuration().toMinutes() / 100f;

        return Math.round((float) (5 * (durationCoef + nbStationsCoef) * (
                Math.random() * dayCoef +
                        Math.random() * timeCoef +
                        Math.random() * typeCoef +
                        Math.random() * classCoef +
                        Math.random() * loadCoef
        )) * 100f) / 100f;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        var that = (Travel) obj;
        return Objects.equals(this.trainNb, that.trainNb) &&
                Objects.equals(this.departure, that.departure) &&
                Objects.equals(this.arrival, that.arrival) &&
                this.wagonNumber == that.wagonNumber &&
                this.seatNumber == that.seatNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(trainNb, departure, arrival, wagonNumber, seatNumber);
    }

    /**
     * Affichage sans la classe ni le prix.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("<ul style=\"list-style: none\">\n");
        sb.append("  <li><strong>").append(trainNb).append("</strong></li>\n");
        sb.append("  <li>Départ : ").append(departure.toString()).append("</li>\n");
        sb.append("  <li>Arrivée : ").append(arrival.toString()).append("</li>\n");
        sb.append("  <li>Durée : ").append(String.format("%02dh%02dm", getDuration().toHours(), getDuration().toMinutesPart())).append("</li>\n");
        if (wagonNumber != -1) {
            sb.append("  <li>Voiture : ").append(wagonNumber).append(", Siège : ").append(seatNumber).append("</li>\n");
        }
        sb.append("</ul>\n");
        return sb.toString();
    }

    /**
     * Affichage avec la classe et le prix.
     * @param train le train sur lequel est effectué le trajet
     * @return le trajet sous forme de liste HTML
     */
    public String toString(Train train) {
        StringBuilder sb = new StringBuilder("<ul style=\"list-style: none\">\n");
        sb.append("  <li><strong>").append(trainNb).append("</strong></li>\n");
        sb.append("  <li>Départ : ").append(departure.toString()).append("</li>\n");
        sb.append("  <li>Arrivée : ").append(arrival.toString()).append("</li>\n");
        sb.append("  <li>Durée : ").append(String.format("%02dh%02dm", getDuration().toHours(), getDuration().toMinutesPart())).append("</li>\n");
        if (wagonNumber != -1) {
            sb.append("  <li>Voiture : ").append(wagonNumber)
                    .append(" (").append(train.getWagon(wagonNumber).getWagonClass() == Wagon.WagonClass.FIRST ? "1ère" : "2nde").append(" classe),")
                    .append(" Siège : ").append(seatNumber).append("</li>\n");
            sb.append("  <li>Prix : ").append(getPrice(train)).append("€</li>\n");
        }
        sb.append("</ul>\n");
        return sb.toString();
    }
}
