package fr.univlyon1.m1if.m1if03.base.classses.train;

import fr.univlyon1.m1if.m1if03.base.classses.geography.Stop;
import fr.univlyon1.m1if.m1if03.base.classses.geography.Station;
import fr.univlyon1.m1if.m1if03.base.utils.SortedLinkedList;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ListIterator;

/**
 * Représente l'horaire d'un train, avec l'ensemble des arrêts ordonnés et des méthodes métier pour y accéder.
 */
public class TimeTable {
    private final List<Stop> timeTable = new SortedLinkedList<>();

    /**
     * Ajoute un arrêt à une gare dans l'ordre chronologique.
     * @param stop  l'arrêt à ajouter
     */
    public void addStop(Stop stop) {
        ((SortedLinkedList<Stop>) timeTable).addOrdered(stop);
    }

    /**
     * Supprime un arrêt de l'horaire.
     * @param stop l'arrêt à supprimer
     */
    public void removeStop(Stop stop) {
        timeTable.removeIf(stop2 -> stop2.equals(stop));
    }

    /**
     * Retourne un arrêt de l'horaire à la gare spécifiée, s'il existe.
     *
     * @param station le nom de la gare à laquelle rechercher l'arrêt
     * @return Le <strong>premier</strong> arrêt correspondant au nom donné, ou null si aucun arrêt n'est trouvé
     */
    public Stop getStopAt(Station station) {
        return timeTable.stream()
                .filter(stop -> stop.station().equals(station))
                .findFirst()
                .orElse(null);
    }

    /**
     * Renvoie la totalité des arrêts, pour traitements spécifiques.
     * @return une <code>List</code> contenant toutes les instances de la classe Stop dans le trajet
     */
    public List<Stop> getAllStops() {
        return timeTable;
    }

    /**
     * Renvoie la liste des arrêts d'un train dans une gare donnée.
     * @param station la gare
     * @return la sous-liste de la liste des arrêts à la station donnée
     */
    public List<Stop> getStopsAt(Station station) {
        return timeTable.stream().filter(stop ->
                stop.station().equals(station)
        ).toList();
    }

    /**
     * Retourne le premier arrêt à une gare après une date et une heure données.
     * @param dateTime la date et l'heure à partir desquelles commencer la recherche
     * @param station le nom de la gare à laquelle on recherche l'arrêt
     * @return Le <strong>premier</strong> arrêt correspondant au nom donné, ou null si aucun arrêt n'est trouvé
     */
    public Stop getStopAtAfter(LocalDateTime dateTime, Station station) {
        return timeTable.stream()
                .dropWhile(stop -> stop.dateTime().isBefore(dateTime))
                .filter(stop -> stop.station().equals(station))
                .findFirst()
                .orElse(null);
    }
    /**
     * Retourne le premier arrêt à une gare après une gare donnée.
     * @param precedingStop l'arrêt après lequel on recherche l'arrêt demandé
     * @param station le nom de la gare où on recherche l'arrêt
     * @return Le <strong>premier</strong> arrêt correspondant au nom donné, ou null si aucun arrêt n'est trouvé
     */
    public Stop getStopAtAfter(Stop precedingStop, Station station) {
        return timeTable.stream()
                .dropWhile(stop ->
                        stop.dateTime().isBefore(precedingStop.dateTime()) ||
                        !stop.station().equals(precedingStop.station()))
                .skip(1)
                .filter(stop -> stop.station().equals(station))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retourne le premier arrêt à une gare avant une gare donnée.
     *
     * @param followingStation le nom de la gare à laquelle on veut que le train s'arrête après
     * @param station      le nom de la gare où on recherche l'arrêt
     * @return Le <strong>premier</strong> arrêt correspondant au nom donné, ou null si aucun arrêt n'est trouvé
     */
    public Stop getStopAtBefore(Station followingStation, Station station) {
        return timeTable.stream()
                .takeWhile(stop -> !stop.station().equals(followingStation))
                .filter(stop -> stop.station().equals(station))
                .findFirst()
                .orElse(null);
    }

    /**
     * Affiche un horaire sous forme de liste HTML.
     * @return une liste HTML avec tous les arrêts d'un train
     */
    public String toString() {
        StringBuilder result = new StringBuilder("<ul>\n");

        boolean extremity = true;
        ListIterator<Stop> iterator = timeTable.listIterator();

        while (iterator.hasNext()) {
            Stop stop = iterator.next();
            if (!iterator.hasNext()) {
                extremity = true;
            }
            result.append("  <li>").append(extremity ? "<strong>" + stop.toString() + "</strong>" : stop.toString()).append("</li>\n");
            if (extremity) {
                extremity = false;
            }
        }
        result.append("</ul>\n");

        return result.toString();
    }
}
