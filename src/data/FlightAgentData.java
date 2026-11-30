
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import src.business.Customer;

public class FlightAgentData {

    public List<Customer> getAllCustomers() {
        return new UserData().findAllCustomers();
    }

    public void addNewCustomer(Customer customer) {

        validateCustomer(customer);

        String sql =
        """
        INSERT INTO USERS (name, password, role)
        VALUES (?, ?, ?)
        """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getName().trim());
            ps.setString(2, customer.getPassword());
            ps.setString(3, "CUSTOMER");

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not add customer: " + e.getMessage(), e);
        }
    }

    public void modifyCustomer(Customer customer) {

        validateCustomer(customer);

        String sql =
        """
        UPDATE USERS SET name = ?, password = ?
        WHERE user_id = ? AND role = 'CUSTOMER'
        """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getName().trim());
            ps.setString(2, customer.getPassword());
            ps.setInt(3, customer.getUserId());

            if (ps.executeUpdate() != 1) {
                throw new IllegalArgumentException(
                    "Customer account not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not modify customer details: "
                + e.getMessage(), e);
        }
    }

    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer is required.");
        }

        if (customer.getName() == null ||
            customer.getName().isBlank()) {

            throw new IllegalArgumentException(
                "Customer name cannot be empty.");
        }

        if (customer.getPassword() == null ||
            customer.getPassword().isBlank()) {

            throw new IllegalArgumentException(
                "Password cannot be empty.");
        }
    }
}
