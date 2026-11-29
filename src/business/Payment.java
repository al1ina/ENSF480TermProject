
package src.business;

import java.time.LocalDate;

public abstract class Payment {

    protected int paymentId;
    protected double amount;
    protected LocalDate paymentDate;
    protected String status;

    public Payment(double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be positive."
            );
        }

        this.amount = amount;
        this.paymentDate = LocalDate.now();
        this.status = "PENDING";
    }

    public abstract boolean process();

    public abstract String getPaymentType();

    public int getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }
}
