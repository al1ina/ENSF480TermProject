
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SeatData {

    // Retrieve available seat numbers for a flight
    public List<Integer> getAvailableSeats(int flightId)
            throws SQLException {

        List<Integer> seats = new ArrayList<>();

        String sql = """
            SELECT seat_number
            FROM SEATS
            WHERE flight_id = ?
            AND is_available = 1
            ORDER BY seat_number
            """;

        try (Connection conn =
                     DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seats.add(rs.getInt("seat_number"));
                }
            }
        }

        return seats;
    }

    // Retrieve the database ID of a specific seat
    public int getSeatId(Connection conn, int flightId,
                         int seatNumber) throws SQLException {

        String sql = """
            SELECT seat_id
            FROM SEATS
            WHERE flight_id = ?
            AND seat_number = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);
            ps.setInt(2, seatNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("seat_id");
                }
            }
        }

        throw new SQLException("Seat not found.");
    }

    // Mark a seat as unavailable
    public void reserveSeat(Connection conn, int seatId)
            throws SQLException {

        String sql = """
            UPDATE SEATS
            SET is_available = 0
            WHERE seat_id = ?
            AND is_available = 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, seatId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "The selected seat is no longer available."
                );
            }
        }
    }

    // Mark a seat as available again
    public void releaseSeat(Connection conn, int seatId)
            throws SQLException {

        String sql = """
            UPDATE SEATS
            SET is_available = 1
            WHERE seat_id = ?
            AND is_available = 0
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, seatId);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "The reserved seat could not be released."
                );
            }
        }
    }
}
