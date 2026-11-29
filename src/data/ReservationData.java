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

    public Reservation createReservation(int customerId, int flightId)
            throws SQLException {
        String sql = """
            INSERT INTO RESERVATIONS (customer_id, flight_id, status)
            SELECT ?, flight_id, 'PENDING'
            FROM FLIGHTS
            WHERE flight_id = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, flightId);

            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException("Flight does not exist: " + flightId);
            }

            try (Statement statement = conn.createStatement();
                 ResultSet rs = statement.executeQuery("SELECT last_insert_rowid()")) {
                if (!rs.next()) {
                    throw new SQLException("Could not retrieve the new reservation ID");
                }
                return findReservation(conn, rs.getInt(1))
                        .orElseThrow(() -> new SQLException(
                                "Could not load the newly created reservation"));
            }
        }
    }

    public Optional<Reservation> findReservationById(int reservationId)
            throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            return findReservation(conn, reservationId);
        }
    }

    public List<Reservation> findReservationsByCustomerId(int customerId)
            throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = RESERVATION_QUERY + " WHERE r.customer_id = ?"
                + " ORDER BY r.reservation_id";

        try (Connection conn = DatabaseManager.getInstance().getConnection();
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

    public void updateReservationFlight(int reservationId, int flightId)
            throws SQLException {
        String sql = """
            UPDATE RESERVATIONS
            SET flight_id = ?
            WHERE reservation_id = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.setInt(2, reservationId);
            requireOneUpdatedRow(ps.executeUpdate(), reservationId);
        }
    }

    public void confirmReservation(int reservationId) throws SQLException {
        updateReservationStatus(reservationId, "CONFIRMED");
    }

    public void cancelReservation(int reservationId) throws SQLException {
        updateReservationStatus(reservationId, "CANCELLED");
    }

    private void updateReservationStatus(int reservationId, String status)
            throws SQLException {
        String sql = """
            UPDATE RESERVATIONS
            SET status = ?
            WHERE reservation_id = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reservationId);
            requireOneUpdatedRow(ps.executeUpdate(), reservationId);
        }
    }

    private Optional<Reservation> findReservation(Connection conn, int reservationId)
            throws SQLException {
        String sql = RESERVATION_QUERY + " WHERE r.reservation_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapReservation(rs))
                        : Optional.empty();
            }
        }
    }

    private Reservation mapReservation(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation(
                rs.getInt("reservation_id"),
                LocalDate.parse(rs.getString("date")),
                "CONFIRMED".equalsIgnoreCase(rs.getString("status")),
                rs.getDouble("price"));
        reservation.modify(
                rs.getInt("flight_id"),
                LocalDate.parse(rs.getString("date")),
                rs.getDouble("price"));
        return reservation;
    }

    private void requireOneUpdatedRow(int rowsUpdated, int reservationId) {
        if (rowsUpdated != 1) {
            throw new IllegalArgumentException(
                    "Reservation does not exist: " + reservationId);
        }
    }
}
