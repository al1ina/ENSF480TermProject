package src.business;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import src.data.PromotionNewsData;
import src.data.UserData;

public class PromotionController {
    private PromotionNewsData promotionNewsData;
    private UserData userData;
    private String lastDistributedMonth;

    public PromotionController() {
        promotionNewsData = new PromotionNewsData();
        userData = new UserData();
        lastDistributedMonth = null;
    }

    public void checkMonthlyPromotion() {
        if (!checkDate()) {
            return;
        }

        String month = YearMonth.now().toString();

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

        recordDistribution();
    }

    private boolean checkDate() {
        String month = YearMonth.now().toString();
        return LocalDate.now().getDayOfMonth() == 1 && !month.equals(lastDistributedMonth);
    }

    private void recordDistribution() {
        lastDistributedMonth = YearMonth.now().toString();
    }

    private void endDistribution() {
        System.out.println("No promotional news available for this month");
    }
}
