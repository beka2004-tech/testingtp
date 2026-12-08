package fr.univlyon1.m1if.m1if03.base.classses.geography;

import java.util.Objects;

/**
 * Représente une gare, terminus ou intermédiaire.
 * @param name le nom de la gare
 * @param city le nom de la ville où se situe la gare
 * @param country le nom du pays où se situe la ville
 */
public record Station(String name, String city, String country) {
    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Station station = (Station) o;
        return Objects.equals(name, station.name);
    }

    @Override
    public String toString() {
        return "<strong>" + name + "</strong> (" + city + ", " + country + ")";
    }
}
