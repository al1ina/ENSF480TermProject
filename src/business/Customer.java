package src.business;
import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private int passportNumber;
    private List<PromotionNews> promotions = new ArrayList<>();
   
    public Customer(int userId, String name, String password) {
        super(userId, name, password);
    }

    public void receivePromotion(PromotionNews news) {
        promotions.add(news);
    }

    public List<PromotionNews> getPromotions() {
        return new ArrayList<>(promotions);
    }
    
}