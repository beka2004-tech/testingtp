package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.exceptions.FullTrainException;
import fr.univlyon1.m1if.m1if03.base.model.Geography;

import javax.naming.NameNotFoundException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.IntStream;

/**
 * Représentation d'une réservation de train.
 */
public class Reservation {
    private static Long counter = 0L;
    private final Long id;
    private final String creatorLogin;
    private String passengerContact;
    private List<Travel> travels;

    /**
     * Pour le reste de l'application.
     * @param creatorLogin     Login de l'utilisateur créateur de la réservation
     * @param passengerContact Contact du passager qui effectue le voyage
     * @param travels   Liste des trajets effectués dans des trains différents
     */
    public Reservation(String creatorLogin, String passengerContact, List<Travel> travels) {
        this.id = counter++;
        this.creatorLogin = creatorLogin;
        this.passengerContact = passengerContact;
        this.travels = travels;
    }

    public Long getId() {
        return id;
    }

    public String getCreatorLogin() {
        return creatorLogin;
    }

    public String getPassengerContact() {
        return passengerContact;
    }

    public void setPassengerContact(String passengerContact) {
        this.passengerContact = passengerContact;
    }

    public List<Travel> getTravels() {
        return travels;
    }

    public void setTravels(List<Travel> travels) {
        this.travels = travels;
    }

    /**
     * Renvoie la durée totale des trajets de la réservation (champ calculé).
     *
     * @return la durée entre le début du premier trajet et la fin du dernier
     */
    public Duration getDuration() {
        if (travels == null || travels.isEmpty()) {
            return null;
        }
        LocalDateTime departure = travels.getFirst().getDeparture().dateTime();
        LocalDateTime arrival = travels.getLast().getArrival().dateTime();
        return Duration.between(departure, arrival);
    }

    /**
     * Renvoie le prix total de la réservation (champ calculé).
     * @param geography la géographie dans laquelle chercher les trains
     * @return la somme des prix de tous les trajets
     */
    public float getPrice(Geography geography) {
        double total = 0;
        for (Travel t : travels) {
            try {
                total += t.getPrice(geography.getTrainByNumber(t.getTrainNb()));
            } catch (NameNotFoundException e) {
                throw new IllegalStateException("Train inconnu dans la réservation : " + t.getTrainNb(), e);
            }
        }
        return (float) total;
    }

    /**
     * Transforme des trajets "incomplets" en trajets réservables, en choisissant la première place libre de chaque train.
     * @param incompleteTravels les trajets sans voiture ni siège
     * @param geography         la géographie dans laquelle retrouver les trains à partir de leur numéro
     * @return la liste des trajets avec une voiture et un siège
     * @throws FullTrainException si l'un des trains n'a plus de place
     */
    public static List<Travel> createReservableTravels(List<Travel> incompleteTravels, Geography geography) throws FullTrainException {
        List<Travel> reservableTravels = new ArrayList<>();
        for (Travel sourceT : incompleteTravels) {
            Train train;
            try {
                train = geography.getTrainByNumber(sourceT.getTrainNb());
            } catch (NameNotFoundException e) {
                throw new IllegalArgumentException("Train inconnu : " + sourceT.getTrainNb(), e);
            }
            Travel destT = null;
            for (int wagonNb : train.getWagonNumbers()) {
                Optional<Integer> availableSeatNb = IntStream.range(0, train.getWagon(wagonNb).booked().size())
                        .filter(j -> !train.getWagon(wagonNb).booked().get(j)) // Filter for false elements
                        .boxed() // Convert IntStream to Stream<Integer>
                        .findFirst();
                if (availableSeatNb.isPresent()) {
                    destT = new Travel(sourceT.getTrainNb(), sourceT.getDeparture(), sourceT.getArrival(), wagonNb, availableSeatNb.get());
                    break;
                }
            }
            if (destT == null) {
                throw new FullTrainException("Nous sommes désolés, il n'y a plus de places dans le train " + train.getTrainNb() + ".");
            } else {
                reservableTravels.add(destT);
            }
        }
        return reservableTravels;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        var that = (Reservation) obj;
        return Objects.equals(this.creatorLogin, that.creatorLogin) &&
                Objects.equals(this.passengerContact, that.passengerContact) &&
                Objects.equals(this.travels, that.travels);
    }

    @Override
    public int hashCode() {
        return Objects.hash(creatorLogin, passengerContact, travels);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("<dl>\n");
        sb.append("  <dt>Numéro :</dt> <dd>").append(id).append("</dd>\n");
        sb.append("  <dt>Créateur :</dt> <dd>").append(creatorLogin).append("</dd>\n");
        sb.append("  <dt>Passager :</dt> <dd>").append(passengerContact).append("</dd>\n");
        sb.append("  <dt>Trajets :</dt> <ol>");
        travels.stream().peek(t -> sb.append("\n    <li>")).map(Travel::toString).peek(sb::append).forEach(t -> sb.append("</li>"));
        sb.append("</ol>\n");
        sb.append("  <dt>Durée :</dt> <dd>").append(getDuration()).append("</dd>\n");
        sb.append("</dl>\n");
        return sb.toString();
    }
}
