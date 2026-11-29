package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import src.business.Customer;
import src.business.FlightAgent;
import src.business.SystemAdministrator;
import src.business.User;

public class UserData {
    //optional because user might not exist in db
    public Optional<User> findByCredentials(String name, String password) throws SQLException {
        String sql = 
        """
        SELECT user_id, name, password, role FROM USERS WHERE name = ? AND password = ?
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
                    case "CUSTOMER" -> new Customer(id, sname, spassword);
                    case "AGENT" -> new FlightAgent(id, sname, spassword);
                    case "ADMIN" -> new SystemAdministrator(id, sname, spassword);
                    default -> throw new SQLException("Unknown role for user " + sname);
                });
            }
        }
    }
}