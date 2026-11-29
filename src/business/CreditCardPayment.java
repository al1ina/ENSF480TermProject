
package src.business;

import java.time.LocalDate;

public class CreditCardPayment extends Payment {

    private final String cardNumber;
    private final LocalDate expiryDate;

    public CreditCardPayment(double amount,
                             String cardNumber,
                             LocalDate expiryDate) {

        super(amount);

        this.cardNumber = cardNumber;
        this.expiryDate = expiryDate;
    }

    @Override
    public boolean process() {

        if (cardNumber == null ||
            !cardNumber.matches("[0-9]{16}") ||
            expiryDate == null ||
            expiryDate.isBefore(LocalDate.now())) {

            status = "FAILED";
            return false;
        }

        status = "COMPLETED";
        return true;
    }

    @Override
    public String getPaymentType() {
        return "CREDIT";
    }
}
