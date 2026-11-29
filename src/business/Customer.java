package src.business;
import java.util.List;
import src.data.PromotionNewsData;

public class Customer extends User {
    private int passportNumber;
    private PromotionNewsData promotionNewsData = new PromotionNewsData();
   
    public Customer(int userId, String name, String password) {
        super(userId, name, password);
    }

    public void receivePromotion(PromotionNews news) {
        promotionNewsData.saveCustomerPromotion(getUserId(), news.getPromotionId());
    }

    public List<PromotionNews> getPromotions() {
        return promotionNewsData.getCustomerPromotions(getUserId());
    }
    
}