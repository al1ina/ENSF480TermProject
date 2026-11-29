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
        String sql = 
        """
        SELECT * FROM MONTHLYPROMOTIONS WHERE month = ?
        """;
        try(Connection conn = DatabaseManager.getInstance().getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, month);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    PromotionNews news = new PromotionNews(rs.getString("title"), rs.getString("details"), rs.getString("month"));
                    promotions.add(news);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not get the monthly promotion news");
        }
        return promotions;
    }
}
