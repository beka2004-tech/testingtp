package fr.univlyon1.m1if.m1if03.base.classses.geography;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Représente un arrêt d'un train à une gare et à une date/heure données.
 * @param station la gare où a lieu l'arrêt
 * @param dateTime la date et l'heure où a lieu l'arrêt
 */
public record Stop(Station station, LocalDateTime dateTime) implements Comparable<Stop> {
    // Format des dates pour les arrêts
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Utile pour le classement dans une <code>SortedLinkedList</code>.
     * @param o the object to be compared.
     * @return l'ordre chronologique entre 2 arrêts
     */
    @Override
    public int compareTo(Stop o) {
        return dateTime.compareTo(o.dateTime());
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Stop stop = (Stop) o;
        return station.equals(stop.station) && Objects.equals(dateTime, stop.dateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(station, dateTime);
    }

    @Override
    public String toString() {
        return "<em>" + dateTime.format(FORMATTER) + "</em> : " + station.toString();
    }
}
