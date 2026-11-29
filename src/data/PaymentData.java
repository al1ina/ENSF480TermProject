
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class PaymentData {

    // Save a completed payment for a reservation
    public void savePayment(Connection conn,
                            int reservationId,
                            String paymentType,
                            double amount) throws SQLException {

        if (paymentType == null ||
                (!paymentType.equals("CREDIT") &&
                 !paymentType.equals("DEBIT") &&
                 !paymentType.equals("PAYPAL"))) {

            throw new IllegalArgumentException(
                "Invalid payment type."
            );
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be positive."
            );
        }

        String sql = """
            INSERT INTO PAYMENTS
            (reservation_id, payment_type, amount,
             payment_date, status)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, reservationId);
            ps.setString(2, paymentType);
            ps.setDouble(3, amount);
            ps.setString(4, LocalDate.now().toString());
            ps.setString(5, "COMPLETED");

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                    "Payment could not be saved."
                );
            }
        }
    }
}
