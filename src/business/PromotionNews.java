package src.business;

import java.time.LocalDate;

public class PromotionNews {
    private int promotionId;
    private String title;
    private String details;
    private String month;

    public PromotionNews(int promotionId, String title, String details, String month) {
        this.promotionId = promotionId;
        this.title = title;
        this.details = details;
        this.month = month;
    }

    public int getPromotionId() {
        return promotionId;
    }

    public String getTitle() {
        return title;
    }

    public String getDetails() {
        return details;
    }

    public String getMonth() {
        return month;
    }

    public boolean isFirstDayOfMonth() {
        return LocalDate.now().getDayOfMonth() == 1;
    }

    public String getPromotionDetails() {
        return title + "\n" + details;
    }
}
