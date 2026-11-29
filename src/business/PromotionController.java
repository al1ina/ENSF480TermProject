package src.business;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import src.data.PromotionNewsData;
import src.data.UserData;

public class PromotionController {
    private PromotionNewsData promotionNewsData;
    private UserData userData;

    public PromotionController() {
        promotionNewsData = new PromotionNewsData();
        userData = new UserData();
    }

    public void checkMonthlyPromotion() {
        checkMonthlyPromotion(LocalDate.now());
    }

    public void checkMonthlyPromotion(LocalDate today) {

        String month = YearMonth.from(today).toString();

        if (!checkDate(today, month)) {
            return;
        }

        List<PromotionNews> promotions = promotionNewsData.getPromotionNews(month);

        if (promotions.isEmpty()) {
            endDistribution();
            return;
        }

        List<Customer> customers = userData.findAllCustomers();

        for (PromotionNews news : promotions) {
            for (Customer customer : customers) {
                customer.receivePromotion(news);
            }
        }

        recordDistribution(month);
    }

    private boolean checkDate(LocalDate today, String month) {
        return today.getDayOfMonth() == 1 && !promotionNewsData.hasBeenDistributed(month);
    }

    private void recordDistribution(String month) {
        promotionNewsData.recordDistribution(month);
    }

    private void endDistribution() {
        System.out.println("No promotional news available for this month");
    }
}
