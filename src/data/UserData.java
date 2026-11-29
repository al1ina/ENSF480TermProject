
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import src.business.Customer;
import src.business.FlightAgent;
import src.business.SystemAdministrator;
import src.business.User;

public class UserData {

    // Optional because the user might not exist in the database.
    public Optional<User> findByCredentials(String name, String password)
            throws SQLException {

        String sql = """
            SELECT user_id, name, password, role
            FROM USERS WHERE name = ? AND password = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                int id = rs.getInt("user_id");
                String sname = rs.getString("name");
                String spassword = rs.getString("password");

                return Optional.of(switch (rs.getString("role")) {
                    case "CUSTOMER" ->
                        new Customer(id, sname, spassword);
                    case "AGENT" ->
                        new FlightAgent(id, sname, spassword);
                    case "ADMIN" ->
                        new SystemAdministrator(id, sname, spassword);
                    default ->
                        throw new SQLException("Unknown role for user " + sname);
                });
            }
        }
    }

    public User findByUsername(String username) {
        String sql = """
            SELECT * FROM USERS WHERE name = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return createUser(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not find user", e);
        }

        return null;
    }

    public List<Customer> findAllCustomers() {
        List<Customer> customers = new ArrayList<>();

        String sql = """
            SELECT * FROM USERS WHERE role = 'CUSTOMER'
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer(
                    rs.getInt("user_id"),
                    rs.getString("name"),
                    rs.getString("password")
                );

                customers.add(customer);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not retrieve customers", e);
        }

        return customers;
    }

    private User createUser(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String name = rs.getString("name");
        String password = rs.getString("password");
        String role = rs.getString("role");

        switch (role) {
            case "CUSTOMER":
                return new Customer(userId, name, password);

            case "AGENT":
                return new FlightAgent(userId, name, password);

            case "ADMIN":
                return new SystemAdministrator(userId, name, password);

            default:
                throw new IllegalArgumentException(
                    "Unknown user role: " + role
                );
        }
    }
}
