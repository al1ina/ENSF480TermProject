package src.business;
import java.util.ArrayList;
import java.util.List;

public class ReservationController{
    private final List<ReservationObserver> observers = new ArrayList<>();

    public void addObserver(ReservationObserver observer){
        observers.add(observer);
    }

    public void removeObserver(ReservationObserver observer){
        observers.remove(observer);
    }

    public void notifyObservers(String message, Reservation reservation){
        for (ReservationObserver observer : observers){
            observer.update(message, reservation);
        }
    }

    public void bookReservation(Reservation reservation, Flight flight){
        if (reservation.getStatus()) {
            throw new IllegalStateException("Reservation is already confirmed");
        }

        flight.reserveSeat();
        reservation.modify(flight.getFlightId(), flight.getDate(), flight.getPrice());
        reservation.confirm();

        notifyObservers("BOOKED", reservation);
    }

    public void cancelReservation(Reservation reservation, Flight flight){
        if (!reservation.getStatus()){
            throw new IllegalStateException("Reservation is not confirmed");
        }
        if (reservation.getFlightId() != flight.getFlightId()) {
            throw new IllegalArgumentException("Flight does not match the reservation");
        }

        reservation.cancel();
        flight.releaseSeat();

        notifyObservers("CANCELLED", reservation);
    }

    public void modifyReservation(Reservation reservation, Flight oldFlight, Flight newFlight){
        if (!reservation.getStatus()) {
            throw new IllegalStateException("Reservation is not confirmed");
        }
        if (reservation.getFlightId() != oldFlight.getFlightId()) {
            throw new IllegalArgumentException("Old flight does not match the reservation");
        }

        boolean changingFlight = oldFlight.getFlightId() != newFlight.getFlightId();
        if (changingFlight && !newFlight.hasAvailableSeats()) {
            throw new IllegalStateException("Flight is full");
        }

        if (changingFlight) {
            newFlight.reserveSeat();
            oldFlight.releaseSeat();
        }

        reservation.modify(newFlight.getFlightId(), newFlight.getDate(), newFlight.getPrice());
        notifyObservers("MODIFIED", reservation);
    }
}
