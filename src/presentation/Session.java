
package src.presentation;

import java.sql.SQLException;
import java.util.List;

import src.business.Customer;
import src.business.Flight;
import src.business.FlightAgent;
import src.business.Payment;
import src.business.Reservation;
import src.business.ReservationController;
import src.business.User;

public class Session {

    private User currentUser;

    private final ReservationController reservationController =
        new ReservationController();

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public ReservationController getReservationController() {
        return reservationController;
    }

    // Book a flight with a selected seat and completed payment
    public Reservation book(Flight flight,
                            int seatNumber,
                            Payment payment) {

        if (!(currentUser instanceof Customer)) {
            throw new IllegalStateException(
                "Only customers can book flights through this interface."
            );
        }

        try {
            return reservationController.bookReservation(
                (Customer) currentUser,
                flight,
                seatNumber,
                payment
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Booking failed: " + e.getMessage(), e
            );
        }
    }

    // Cancel an existing reservation
    public void cancel(Reservation reservation) {

        try {
            reservationController.cancelReservation(
                currentUser,
                reservation.getReservationId()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Cancellation failed: " + e.getMessage(), e
            );
        }
    }

    // Modify an existing reservation
    public void modify(Reservation reservation,
                       Flight newFlight,
                       int newSeatNumber) {

        try {
            reservationController.modifyReservation(
                currentUser,
                reservation.getReservationId(),
                newFlight,
                newSeatNumber
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Modification failed: " + e.getMessage(), e
            );
        }
    }

    // Retrieve the flight associated with a reservation
    public Flight getFlight(Reservation reservation) {

        try {
            return reservationController.getFlight(
                reservation.getFlightId()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not retrieve flight: " + e.getMessage(), e
            );
        }
    }

    // Retrieve reservations belonging to the current customer
    public List<Reservation> getMyReservations() {

        if (!(currentUser instanceof Customer)) {
            return List.of();
        }

        try {
            return reservationController.getCustomerReservations(
                currentUser.getUserId()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not retrieve reservations: "
                    + e.getMessage(), e
            );
        }
    }

    // Retrieve all reservations for a flight agent
    public List<Reservation> getAllReservations() {

        if (!(currentUser instanceof FlightAgent)) {
            throw new IllegalStateException(
                "Only flight agents can view all reservations."
            );
        }

        try {
            return reservationController.getAllReservations();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not retrieve reservations: "
                    + e.getMessage(), e
            );
        }
    }

    // Retrieve available seats for a selected flight
    public List<Integer> getAvailableSeats(Flight flight) {

        try {
            return reservationController.getAvailableSeats(
                flight.getFlightId()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Could not retrieve available seats: "
                    + e.getMessage(), e
            );
        }
    }
}
