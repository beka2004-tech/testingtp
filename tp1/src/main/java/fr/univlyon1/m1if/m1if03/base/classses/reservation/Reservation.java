package fr.univlyon1.m1if.m1if03.base.classses.reservation;

import fr.univlyon1.m1if.m1if03.base.classses.train.Train;
import fr.univlyon1.m1if.m1if03.base.exceptions.FullTrainException;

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
    private final Customer creator;
    private Passenger passenger;
    private List<Travel> travels;

    /**
     * Pour le reste de l'application.
     * @param creator   Utilisateur créateur de la réservation
     * @param passenger Passager qui effectue le voyage
     * @param travels   Liste des trajets effectués dans des trains différents
     */
    public Reservation(Customer creator, Passenger passenger, List<Travel> travels) {
        this.id = counter++;
        this.creator = creator;
        this.passenger = passenger;
        this.travels = travels;
    }

    public Long getId() {
        return id;
    }

    public Customer getCreator() {
        return creator;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void setPassenger(Passenger passenger) {
        this.passenger = passenger;
    }

    public List<Travel> getTravels() {
        return travels;
    }

    public void setTravels(List<Travel> travels) {
        this.travels = travels;
    }

    /**
     * Méthode peu académique pour la gestion de l'ID des réservations à la @GeneratedValue...
     */
    public static void incrementCounter() {
        counter++;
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
     *
     * @return la somme des prix de tous les trajets
     */
    public float getPrice() {
        return (float) travels.stream().mapToDouble(Travel::getPrice).sum();
    }

    public static List<Travel> createReservableTravels(List<Travel> incompleteTravels) throws FullTrainException {
        List<Travel> reservableTravels = new ArrayList<>();
        for (Travel sourceT : incompleteTravels) {
            Train train = sourceT.getTrain();
            Travel destT = null;
            for (int wagonNb : train.getWagonNumbers()) {
                Optional<Integer> availableSeatNb = IntStream.range(0, train.getWagon(wagonNb).booked().size())
                        .filter(j -> !train.getWagon(wagonNb).booked().get(j)) // Filter for false elements
                        .boxed() // Convert IntStream to Stream<Integer>
                        .findFirst();
                if (availableSeatNb.isPresent()) {
                    destT = new Travel(train, sourceT.getDeparture(), sourceT.getArrival(), wagonNb, availableSeatNb.get());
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
        return Objects.equals(this.creator, that.creator) &&
                Objects.equals(this.passenger, that.passenger) &&
                Objects.equals(this.travels, that.travels);
    }

    @Override
    public int hashCode() {
        return Objects.hash(creator, passenger, travels);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("<dl>\n");
        sb.append("  <dt>ID:</dt> <dd>").append(id).append("</dd>\n");
        sb.append("  <dt>Creator:</dt> <dd>").append(creator.getLogin()).append("</dd>\n");
        sb.append("  <dt>Passenger:</dt> <dd>").append(passenger.getFirstName()).append(" ").append(passenger.getLastName()).append("</dd>\n");
        sb.append("  <dt>Price:</dt> <dd>").append(getPrice()).append("</dd>\n");
        sb.append("  <dt>Travels:</dt> <ol>");
        travels.stream().peek(t -> sb.append("\n    <li>")).map(Travel::toString).peek(sb::append).forEach(t -> sb.append("</li>"));
        sb.append("</ol>\n");
        sb.append("  <dt>Duration:</dt> <dd>").append(getDuration()).append("</dd>\n");
        sb.append("</dl>\n");
        return sb.toString();
    }
}
