package src.business;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import src.data.DatabaseManager;
import src.data.ReservationData;
import src.data.SeatData;
import src.data.PaymentData;
import src.data.FlightData;
import java.util.ArrayList;
import java.util.List;

public class ReservationController{
    private final List<ReservationObserver> observers = new ArrayList<>();

    private final ReservationData reservationData = new ReservationData();
    private final SeatData seatData = new SeatData();
    private final PaymentData paymentData = new PaymentData();
    private final FlightData flightData = new FlightData();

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


    // Create and persist a confirmed reservation
    public Reservation bookReservation(Customer customer,
                                       Flight flight,
                                       int seatNumber,
                                       Payment payment)
            throws SQLException {

        if (customer == null || flight == null) {
            throw new IllegalArgumentException(
                "Customer and flight are required."
            );
        }

        if (payment == null || !payment.isCompleted()) {
            throw new IllegalStateException(
                "Payment must be completed before booking."
            );
        }

        Reservation reservation;

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            conn.setAutoCommit(false);

            try {
                Flight currentFlight = flightData.findFlightById(
                    conn, flight.getFlightId()
                );

                if (currentFlight.getDate().isBefore(LocalDate.now())) {
                    throw new IllegalStateException(
                        "Cannot book a past flight."
                    );
                }

                if (Math.abs(payment.getAmount()
                        - currentFlight.getPrice()) > 0.001) {

                    throw new IllegalArgumentException(
                        "Payment amount does not match flight price."
                    );
                }

                int seatId = seatData.getSeatId(
                    conn,
                    currentFlight.getFlightId(),
                    seatNumber
                );

                reservation = reservationData.createReservation(
                    conn,
                    customer.getUserId(),
                    currentFlight.getFlightId()
                );

                seatData.reserveSeat(conn, seatId);

                reservationData.linkSeatToReservation(
                    conn,
                    reservation.getReservationId(),
                    seatId
                );

                paymentData.savePayment(
                    conn,
                    reservation.getReservationId(),
                    payment.getPaymentType(),
                    payment.getAmount()
                );

                reservationData.confirmReservation(
                    conn,
                    reservation.getReservationId()
                );

                reservation.confirm();

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }

        notifyObservers("BOOKED", reservation);

        return reservation;
    }


    // Verify that a user is allowed to manage a reservation
    private void verifyReservationAccess(Connection conn,
                                         User user,
                                         int reservationId)
            throws SQLException {

        if (user instanceof FlightAgent) {
            return;
        }

        if (user instanceof Customer) {

            int customerId = reservationData.findCustomerId(
                conn, reservationId
            );

            if (customerId == user.getUserId()) {
                return;
            }
        }

        throw new IllegalStateException(
            "You are not authorized to manage this reservation."
        );
    }


    // Cancel a reservation and release its associated seats
    public void cancelReservation(User user, int reservationId)
            throws SQLException {

        Reservation reservation;

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            conn.setAutoCommit(false);

            try {
                verifyReservationAccess(
                    conn, user, reservationId
                );

                reservation = reservationData.findReservation(
                    conn, reservationId
                ).orElseThrow(() -> new IllegalArgumentException(
                    "Reservation not found."
                ));

                if (!reservation.getStatus()) {
                    throw new IllegalStateException(
                        "Reservation is not confirmed."
                    );
                }

                // Preserve the existing cancellation policy
                reservation.cancel();

                List<Integer> seatIds =
                    reservationData.findReservedSeatIds(
                        conn, reservationId
                    );

                reservationData.removeReservationSeats(
                    conn, reservationId
                );

                for (int seatId : seatIds) {
                    seatData.releaseSeat(conn, seatId);
                }

                reservationData.cancelReservation(
                    conn, reservationId
                );

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }

        notifyObservers("CANCELLED", reservation);
    }


    // Modify a reservation and assign a new seat
    public void modifyReservation(User user,
                                  int reservationId,
                                  Flight newFlight,
                                  int newSeatNumber)
            throws SQLException {

        if (newFlight == null) {
            throw new IllegalArgumentException(
                "A new flight must be selected."
            );
        }

        Reservation reservation;

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            conn.setAutoCommit(false);

            try {
                verifyReservationAccess(
                    conn, user, reservationId
                );

                reservation = reservationData.findReservation(
                    conn, reservationId
                ).orElseThrow(() -> new IllegalArgumentException(
                    "Reservation not found."
                ));

                if (!reservation.getStatus()) {
                    throw new IllegalStateException(
                        "Reservation is not confirmed."
                    );
                }

                Flight currentFlight = flightData.findFlightById(
                    conn, newFlight.getFlightId()
                );

                if (currentFlight.getDate().isBefore(LocalDate.now())) {
                    throw new IllegalStateException(
                        "Cannot select a past flight."
                    );
                }

                int newSeatId = seatData.getSeatId(
                    conn,
                    currentFlight.getFlightId(),
                    newSeatNumber
                );

                List<Integer> oldSeatIds =
                    reservationData.findReservedSeatIds(
                        conn, reservationId
                    );

                // No change required if the same seat is selected
                if (reservation.getFlightId()
                        == currentFlight.getFlightId()
                        && oldSeatIds.size() == 1
                        && oldSeatIds.contains(newSeatId)) {

                    conn.commit();
                    return;
                }

                seatData.reserveSeat(conn, newSeatId);

                reservationData.removeReservationSeats(
                    conn, reservationId
                );

                for (int oldSeatId : oldSeatIds) {
                    seatData.releaseSeat(conn, oldSeatId);
                }

                reservationData.updateReservationFlight(
                    conn,
                    reservationId,
                    currentFlight.getFlightId()
                );

                reservationData.linkSeatToReservation(
                    conn,
                    reservationId,
                    newSeatId
                );

                paymentData.adjustPayment(
                    conn,
                    reservationId,
                    currentFlight.getPrice()
                );

                reservation.modify(
                    currentFlight.getFlightId(),
                    currentFlight.getDate(),
                    currentFlight.getPrice()
                );

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }
        }

        notifyObservers("MODIFIED", reservation);
    }


    public List<Reservation> getCustomerReservations(int customerId)
            throws SQLException {

        return reservationData.findReservationsByCustomerId(
            customerId
        );
    }

    public List<Reservation> getAllReservations()
            throws SQLException {

        return reservationData.findAllReservations();
    }

    public Flight getFlight(int flightId)
            throws SQLException {

        return flightData.findFlightById(flightId);
    }

    public List<Integer> getAvailableSeats(int flightId)
            throws SQLException {

        return seatData.getAvailableSeats(flightId);
    }



}
