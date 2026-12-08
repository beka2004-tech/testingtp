package fr.univlyon1.m1if.m1if03.base.classses.geography;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Représente un arrêt d'un train à une gare et à une date/heure données.
 * @param station la gare où a lieu l'arrêt
 * @param dateTime la date et l'heure où a lieu l'arrêt
 */
public record Stop(Station station, LocalDateTime dateTime) implements Comparable<Stop> {
    // Format des dates utilisé en interne
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    // Format des dates utilisé pour l'affichage
    public static final DateTimeFormatter FRENCH_FORMATTER = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy - HH:mm", Locale.FRANCE);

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
        return "<em>" + dateTime.format(FRENCH_FORMATTER) + "</em> : " + station.toString();
    }
}
