package src.business;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SystemTimer {
    private PromotionController promotionController;
    private ScheduledExecutorService scheduler;
    private boolean started = false;

    public SystemTimer() {
        promotionController = new PromotionController();
        scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task);
            thread.setDaemon(true);
            return thread;
        });
    }
    
    public synchronized void start() {
        if (started || scheduler.isShutdown()) {
            return;
        }

        scheduler.scheduleWithFixedDelay(() -> {
            try {
                promotionController.checkMonthlyPromotion();
            } catch (RuntimeException e) {
                System.err.println("Monthly promotion distribution failed: " + e.getMessage());
            }
        }, 0, 1, TimeUnit.MINUTES);

        started = true;
    }

    public synchronized void stop() {
        scheduler.shutdown();
    }
}
