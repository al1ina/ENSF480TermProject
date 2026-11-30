
package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.sql.ResultSet;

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
                    "Invalid payment type.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive.");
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
                        "Payment could not be saved.");
            }
        }
    }

    public void adjustPayment(Connection conn,
            int reservationId,
            double newPrice) throws SQLException {

        String totalSql = """
                SELECT COALESCE(SUM(amount), 0)
                FROM PAYMENTS
                WHERE reservation_id = ?
                AND status IN ('COMPLETED', 'REFUNDED')
                """;

        double paidAmount;

        try (PreparedStatement ps = conn.prepareStatement(totalSql)) {

            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {
                paidAmount = rs.next() ? rs.getDouble(1) : 0;
            }
        }

        double difference = Math.round((newPrice - paidAmount) * 100.0) / 100.0;

        if (Math.abs(difference) < 0.01) {
            return;
        }

        String methodSql = """
                SELECT payment_type
                FROM PAYMENTS
                WHERE reservation_id = ?
                AND status = 'COMPLETED'
                ORDER BY payment_id
                LIMIT 1
                """;

        String paymentType;

        try (PreparedStatement ps = conn.prepareStatement(methodSql)) {

            ps.setInt(1, reservationId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalStateException(
                            "No original payment found.");
                }

                paymentType = rs.getString("payment_type");
            }
        }

        // Additional charge
        if (difference > 0) {

            savePayment(conn, reservationId,
                    paymentType, difference);

            return;
        }

        // Simulated refund
        String refundSql = """
                INSERT INTO PAYMENTS
                (reservation_id, payment_type, amount,
                 payment_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(refundSql)) {

            ps.setInt(1, reservationId);
            ps.setString(2, paymentType);
            ps.setDouble(3, difference);
            ps.setString(4, LocalDate.now().toString());
            ps.setString(5, "REFUNDED");

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Refund could not be recorded.");
            }
        }
    }

}
