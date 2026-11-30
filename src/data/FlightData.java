package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

import src.business.Flight;
import src.business.SearchCriteria;

public class FlightData {
    public List<Flight> findFlights(SearchCriteria criteria)
            throws SQLException {

        return findFlights(
                criteria.getOrigin(),
                criteria.getDestination(),
                criteria.getDate(),
                criteria.getAirline());
    }

    public List<Flight> findFlights(String origin,
            String destination,
            LocalDate date,
            String airline)
            throws SQLException {

        List<Flight> results = new ArrayList<>();

        String sql = """
                SELECT f.*,
                    (SELECT COUNT(*)
                    FROM SEATS s
                    WHERE s.flight_id = f.flight_id
                    AND s.is_available = 1) AS available_seats
                FROM FLIGHTS f
                WHERE LOWER(f.origin) = LOWER(?)
                AND LOWER(f.destination) = LOWER(?)
                AND f.date = ?
                AND (? IS NULL OR LOWER(f.airline) = LOWER(?))
                """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();

                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, origin);
            ps.setString(2, destination);
            ps.setString(3, date.toString());
            ps.setString(4, airline);
            ps.setString(5, airline);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Flight flight = new Flight(
                            rs.getInt("flight_id"),
                            rs.getString("flight_number"),
                            rs.getString("airline"),
                            rs.getString("origin"),
                            rs.getString("destination"),
                            LocalDate.parse(rs.getString("date")),
                            rs.getString("time"),
                            rs.getDouble("price"),
                            rs.getInt("available_seats"));

                    results.add(flight);
                }
            }
        }

        return results;
    }

    public void addFlight(Flight flight) {
        int seatCount = flight.getAvailableSeats();
        if (seatCount < 0) {
            throw new IllegalArgumentException("Seat count cannot be negative.");
        }

        String flightSql = """
                INSERT INTO FLIGHTS (flight_number, destination, origin, airline, date, price, time)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        String seatSql = """
                INSERT INTO SEATS (flight_id, seat_number, is_available)
                VALUES (?, ?, 1)
                """;

        try (Connection conn = DatabaseManager.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                int flightId;
                try (PreparedStatement ps = conn.prepareStatement(
                        flightSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, flight.getFlightNumber());
                    ps.setString(2, flight.getDestination());
                    ps.setString(3, flight.getOrigin());
                    ps.setString(4, flight.getAirline());
                    ps.setString(5, flight.getDate().toString());
                    ps.setDouble(6, flight.getPrice());
                    ps.setString(7, flight.getTime());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No flight ID was generated.");
                        }
                        flightId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(seatSql)) {
                    for (int seat = 1; seat <= seatCount; seat++) {
                        ps.setInt(1, flightId);
                        ps.setInt(2, seat);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            String msg = e.getMessage() != null && e.getMessage().contains("UNIQUE")
                    ? "A flight with number " + flight.getFlightNumber() + " already exists."
                    : e.getMessage();
            throw new RuntimeException(msg, e);
        }
    }

    public void removeFlight(Flight flight) {

        int flightId = flight.getFlightId();

        String checkSql = """
                SELECT COUNT(*)
                FROM RESERVATIONS
                WHERE flight_id = ?
                """;

        String deleteSeatsSql = """
                DELETE FROM SEATS
                WHERE flight_id = ?
                """;

        String deleteFlightSql = """
                DELETE FROM FLIGHTS
                WHERE flight_id = ?
                """;

        try (Connection conn = DatabaseManager.getInstance().getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Protect existing reservation history
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {

                    ps.setInt(1, flightId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException(
                                    "Cannot delete a flight with reservation history.");
                        }
                    }
                }

                // Remove associated seats first
                try (PreparedStatement ps = conn.prepareStatement(deleteSeatsSql)) {

                    ps.setInt(1, flightId);
                    ps.executeUpdate();
                }

                // Remove the flight
                try (PreparedStatement ps = conn.prepareStatement(deleteFlightSql)) {

                    ps.setInt(1, flightId);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "Flight not found.");
                    }
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Flight deletion failed: " + e.getMessage(), e);
        }
    }

    public void updateFlight(Flight flight) {
        String sql = """
                UPDATE FLIGHTS
                SET flight_number = ?, origin = ?, destination = ?, airline = ?, date = ?, price = ?, time = ?
                WHERE flight_id = ?
                """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, flight.getFlightNumber());
            ps.setString(2, flight.getOrigin());
            ps.setString(3, flight.getDestination());
            ps.setString(4, flight.getAirline());
            ps.setString(5, flight.getDate().toString());
            ps.setDouble(6, flight.getPrice());
            ps.setString(7, flight.getTime());
            ps.setInt(8, flight.getFlightId());

            if (ps.executeUpdate() != 1) {
                throw new RuntimeException("No flight with ID " + flight.getFlightId());
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not modify flight: " + e.getMessage(), e);
        }
    }

    // Retrieve a specific flight using its database ID
    public Flight findFlightById(int flightId)
            throws SQLException {

        try (Connection conn = DatabaseManager.getInstance().getConnection()) {

            return findFlightById(conn, flightId);
        }
    }

    // Retrieve a flight within an existing transaction
    public Flight findFlightById(Connection conn, int flightId)
            throws SQLException {

        String sql = """
                SELECT f.*,
                    (
                        SELECT COUNT(*)
                        FROM SEATS s
                        WHERE s.flight_id = f.flight_id
                        AND s.is_available = 1
                    ) AS available_seats
                FROM FLIGHTS f
                WHERE f.flight_id = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, flightId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Flight(
                            rs.getInt("flight_id"),
                            rs.getString("flight_number"),
                            rs.getString("airline"),
                            rs.getString("origin"),
                            rs.getString("destination"),
                            LocalDate.parse(rs.getString("date")),
                            rs.getString("time"),
                            rs.getDouble("price"),
                            rs.getInt("available_seats"));
                }
            }
        }

        throw new SQLException(
                "Flight not found: " + flightId);
    }

}
