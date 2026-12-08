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
    private final Train train;
    private final Stop departure;
    private final Stop arrival;
    private int wagonNumber;
    private int seatNumber;

    /**
     * Constructeur permettant de créer un trajet "incomplet", pour la consultation simple des horaires possibles.
     * <strong>Ne doit pas être utilisé dans une réservation.</strong>
     */
    public Travel(Train train, Stop departure, Stop arrival) {
        this(train, departure, arrival, -1, -1);
    }

    /**
     * Constructeur à utiliser pour un trajet "complet", c'est-à-dire pouvant être inclus dans une réservation.
     * @param train       le train sur lequel est effectué le trajet
     * @param departure   l'arrêt (gare, jour et heure) de départ
     * @param arrival     l'arrêt (gare, jour et heure) d'arrivée
     * @param wagonNumber le numéro de voiture dans laquelle le siège est réservé
     * @param seatNumber  le numéro de siège réservé
     */
    public Travel(Train train, Stop departure, Stop arrival, int wagonNumber, int seatNumber) {
        this.train = train;
        this.departure = departure;
        this.arrival = arrival;
        this.wagonNumber = wagonNumber;
        this.seatNumber = seatNumber;
    }

    public Train getTrain() {
        return train;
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
     * @return le prix du trajet calculé au doigt mouillé en fonction de règles pifométriques qui changent tout le temps
     */
    @SuppressWarnings("checkstyle:MissingSwitchDefault")
    public float getPrice() {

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
        return Objects.equals(this.train, that.train) &&
                Objects.equals(this.departure, that.departure) &&
                Objects.equals(this.arrival, that.arrival) &&
                this.wagonNumber == that.wagonNumber &&
                this.seatNumber == that.seatNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(train, departure, arrival, wagonNumber, seatNumber);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("<dl>\n");
        sb.append("  <dt>Train:</dt> <dd>").append(train.getTrainNb()).append("</dd>\n");
        sb.append("  <dt>Departure:</dt> <dd>").append(departure.toString()).append("</dd>\n");
        sb.append("  <dt>Arrival:</dt> <dd>").append(arrival.toString()).append("</dd>\n");
        sb.append("  <dt>Duration:</dt> <dd>").append(getDuration()).append("</dd>\n");
        if (wagonNumber != -1) {
            sb.append("  <dt>Wagon:</dt> <dd>").append(wagonNumber).append("</dd>\n");
            sb.append("  <dt>Seat:</dt> <dd>").append(seatNumber).append("</dd>\n");
            sb.append("  <dt>Class:</dt> <dd>").append(train.getWagon(wagonNumber).getWagonClass() == Wagon.WagonClass.FIRST ? "1" : "2").append("</dd>\n");
            sb.append("  <dt>Price:</dt> <dd>").append(getPrice()).append("</dd>\n");
        }
        sb.append("</dl>\n");
        return sb.toString();
    }
}
