package src.presentation;

import java.util.*;

import src.business.Flight;
import src.business.Reservation;
import src.business.ReservationController;
import src.business.User;


public class Session {
    private User currentUser;
    private final ReservationController reservationController = new ReservationController();
    private final Map<String, List<Reservation>> reservationsByUser = new HashMap<>();
    private final Map<Integer, Flight> flightsById = new HashMap<>();
    private int nextReservationId = 1;
    private int nextPaymentId = 1;

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }
    public ReservationController getReservationController() { return reservationController; }
    public int nextPaymentId() { return nextPaymentId++; }

    public Reservation book(Flight flight) {
        Reservation r = new Reservation(nextReservationId++, flight.getDate(), false, flight.getPrice());
        reservationController.bookReservation(r, flight);           // reserves seat + confirms
        reservationsByUser.computeIfAbsent(currentUser.getName(), k -> new ArrayList<>()).add(r);
        flightsById.put(flight.getFlightId(), flight);
        return r;
    }

    public void cancel(Reservation r) {
        reservationController.cancelReservation(r, getFlight(r));
    }

    public void modify(Reservation r, Flight newFlight) {
        reservationController.modifyReservation(r, getFlight(r), newFlight);
        flightsById.put(newFlight.getFlightId(), newFlight);
    }

    public Flight getFlight(Reservation r) {
        return flightsById.get(r.getFlightId());
    }

    public List<Reservation> getMyReservations() {
        return new ArrayList<>(reservationsByUser.getOrDefault(currentUser.getName(), List.of()));
    }

    public List<Reservation> getAllReservations() {
        List<Reservation> all = new ArrayList<>();
        reservationsByUser.values().forEach(all::addAll);
        all.sort(Comparator.comparingInt(Reservation::getReservationId));
        return all;
    }
}
