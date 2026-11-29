
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.business.Reservation;

public class ReservationData {

    private static final String RESERVATION_QUERY = """
        SELECT r.reservation_id, r.flight_id, r.status, f.date, f.price
        FROM RESERVATIONS r
        JOIN FLIGHTS f ON f.flight_id = r.flight_id
        """;

    // Create a reservation using a separate connection
    public Reservation createReservation(int customerId, int flightId)
            throws SQLException {

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            return createReservation(conn, customerId, flightId);
        }
    }

    // Create a reservation within an existing transaction
    public Reservation createReservation(Connection conn,
                                         int customerId,
                                         int flightId)
            throws SQLException {

        String sql = """
            INSERT INTO RESERVATIONS
                (customer_id, flight_id, status)
            SELECT ?, flight_id, 'PENDING'
            FROM FLIGHTS
            WHERE flight_id = ?
            AND EXISTS (
                SELECT 1 FROM USERS
                WHERE user_id = ?
                AND role = 'CUSTOMER'
            )
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setInt(2, flightId);
            ps.setInt(3, customerId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "Flight or customer does not exist."
                );
            }

            try (Statement statement = conn.createStatement();
                 ResultSet rs = statement.executeQuery(
                     "SELECT last_insert_rowid()")) {

                if (!rs.next()) {
                    throw new SQLException(
                        "Could not retrieve the new reservation ID."
                    );
                }

                return findReservation(conn, rs.getInt(1))
                    .orElseThrow(() -> new SQLException(
                        "Could not load the newly created reservation."
                    ));
            }
        }
    }

    // Retrieve a reservation by ID
    public Optional<Reservation> findReservationById(int reservationId)
            throws SQLException {

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            return findReservation(conn, reservationId);
        }
    }

    // Retrieve a reservation within an existing transaction
    public Optional<Reservation> findReservation(
            Connection conn, int reservationId)
            throws SQLException {

        String sql = RESERVATION_QUERY
                + " WHERE r.reservation_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                    ? Optional.of(mapReservation(rs))
                    : Optional.empty();
            }
        }
    }

    // Retrieve reservations belonging to one customer
    public List<Reservation> findReservationsByCustomerId(
            int customerId) throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = RESERVATION_QUERY
                + " WHERE r.customer_id = ?"
                + " ORDER BY r.reservation_id";

        try (Connection conn =
                DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reservations.add(mapReservation(rs));
                }
            }
        }

        return reservations;
    }

    // Retrieve all reservations for flight agents
    public List<Reservation> findAllReservations()
            throws SQLException {

        List<Reservation> reservations = new ArrayList<>();

        String sql = RESERVATION_QUERY
                + " ORDER BY r.reservation_id";

        try (Connection conn =
                DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                reservations.add(mapReservation(rs));
            }
        }

        return reservations;
    }

    // Retrieve the owner of a reservation
    public int findCustomerId(Connection conn, int reservationId)
            throws SQLException {

        String sql = """
            SELECT customer_id
            FROM RESERVATIONS
            WHERE reservation_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("customer_id");
                }
            }
        }

        throw new SQLException("Reservation does not exist.");
    }

    // Update the flight using a separate connection
    public void updateReservationFlight(int reservationId,
                                        int flightId)
            throws SQLException {

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            updateReservationFlight(conn, reservationId, flightId);
        }
    }

    // Update the flight within an existing transaction
    public void updateReservationFlight(Connection conn,
                                        int reservationId,
                                        int flightId)
            throws SQLException {

        String sql = """
            UPDATE RESERVATIONS
            SET flight_id = ?
            WHERE reservation_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            ps.setInt(2, reservationId);

            requireOneUpdatedRow(
                ps.executeUpdate(), reservationId
            );
        }
    }

    // Confirm a reservation using a separate connection
    public void confirmReservation(int reservationId)
            throws SQLException {

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            confirmReservation(conn, reservationId);
        }
    }

    // Confirm a reservation within an existing transaction
    public void confirmReservation(Connection conn,
                                   int reservationId)
            throws SQLException {

        updateReservationStatus(
            conn, reservationId, "CONFIRMED"
        );
    }

    // Cancel a reservation using a separate connection
    public void cancelReservation(int reservationId)
            throws SQLException {

        try (Connection conn =
                DatabaseManager.getInstance().getConnection()) {

            cancelReservation(conn, reservationId);
        }
    }

    // Cancel a reservation within an existing transaction
    public void cancelReservation(Connection conn,
                                  int reservationId)
            throws SQLException {

        updateReservationStatus(
            conn, reservationId, "CANCELLED"
        );
    }

    // Update reservation status
    private void updateReservationStatus(Connection conn,
                                         int reservationId,
                                         String status)
            throws SQLException {

        String sql = """
            UPDATE RESERVATIONS
            SET status = ?
            WHERE reservation_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, reservationId);

            requireOneUpdatedRow(
                ps.executeUpdate(), reservationId
            );
        }
    }

    // Associate a reserved seat with a reservation
    public void linkSeatToReservation(Connection conn,
                                      int reservationId,
                                      int seatId)
            throws SQLException {

        String sql = """
            INSERT INTO RESERVATION_SEATS
                (reservation_id, seat_id)
            SELECT r.reservation_id, s.seat_id
            FROM RESERVATIONS r
            JOIN SEATS s ON s.flight_id = r.flight_id
            WHERE r.reservation_id = ?
            AND s.seat_id = ?
            AND s.is_available = 0
            AND NOT EXISTS (
                SELECT 1 FROM RESERVATION_SEATS
                WHERE seat_id = s.seat_id
            )
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);
            ps.setInt(2, seatId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "Could not associate seat with reservation."
                );
            }
        }
    }

    // Retrieve seat IDs associated with a reservation
    public List<Integer> findReservedSeatIds(Connection conn,
                                             int reservationId)
            throws SQLException {

        List<Integer> seatIds = new ArrayList<>();

        String sql = """
            SELECT seat_id
            FROM RESERVATION_SEATS
            WHERE reservation_id = ?
            ORDER BY seat_id
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seatIds.add(rs.getInt("seat_id"));
                }
            }
        }

        return seatIds;
    }

    // Remove seat associations during cancellation or modification
    public void removeReservationSeats(Connection conn,
                                       int reservationId)
            throws SQLException {

        String sql = """
            DELETE FROM RESERVATION_SEATS
            WHERE reservation_id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);
            ps.executeUpdate();
        }
    }

    // Convert a database record into a Reservation object
    private Reservation mapReservation(ResultSet rs)
            throws SQLException {

        Reservation reservation = new Reservation(
            rs.getInt("reservation_id"),
            LocalDate.parse(rs.getString("date")),
            "CONFIRMED".equalsIgnoreCase(rs.getString("status")),
            rs.getDouble("price")
        );

        reservation.modify(
            rs.getInt("flight_id"),
            LocalDate.parse(rs.getString("date")),
            rs.getDouble("price")
        );

        return reservation;
    }

    private void requireOneUpdatedRow(int rowsUpdated,
                                      int reservationId) {

        if (rowsUpdated != 1) {
            throw new IllegalArgumentException(
                "Reservation does not exist: " + reservationId
            );
        }
    }
}
