package src.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import src.business.PromotionNews;

public class PromotionNewsData {

    public List<PromotionNews> getPromotionNews(String month) {
        List<PromotionNews> promotions = new ArrayList<>();

        String sql = """
            SELECT * FROM MONTHLYPROMOTIONS WHERE month = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, month);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    promotions.add(createPromotion(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not get the monthly promotion news", e
            );
        }

        return promotions;
    }

    public void saveCustomerPromotion(int customerId, int promotionId) {

        String sql = """
            INSERT INTO CUSTOMER_PROMOTIONS
                (customer_id, promotion_id)
            VALUES (?, ?)
            ON CONFLICT(customer_id, promotion_id) DO NOTHING
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setInt(2, promotionId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not save customer promotion", e
            );
        }
    }

    public List<PromotionNews> getCustomerPromotions(int customerId) {
        List<PromotionNews> promotions = new ArrayList<>();

        String sql = """
            SELECT p.*
            FROM MONTHLYPROMOTIONS p
            JOIN CUSTOMER_PROMOTIONS cp
                ON p.promotion_id = cp.promotion_id
            WHERE cp.customer_id = ?
            ORDER BY p.month DESC, p.promotion_id
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    promotions.add(createPromotion(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not retrieve customer promotions", e
            );
        }

        return promotions;
    }

    public boolean hasBeenDistributed(String month) {

        String sql = """
            SELECT month FROM PROMOTION_DISTRIBUTION
            WHERE month = ?
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, month);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not check promotion distribution", e
            );
        }
    }

    public void recordDistribution(String month) {

        String sql = """
            INSERT INTO PROMOTION_DISTRIBUTION (month)
            VALUES (?)
            ON CONFLICT(month) DO NOTHING
            """;

        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, month);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                "Could not record promotion distribution", e
            );
        }
    }

    private PromotionNews createPromotion(ResultSet rs)
            throws SQLException {

        return new PromotionNews(
            rs.getInt("promotion_id"),
            rs.getString("title"),
            rs.getString("details"),
            rs.getString("month")
        );
    }
}
