
package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import src.business.Payment;
import src.business.CreditCardPayment;
import src.business.PayPalPayment;

// Simulated payment entry. Nothing is really charged.

public class PaymentDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter EXPIRY_FORMAT =
        DateTimeFormatter.ofPattern("MM/yy");

    private final double amount;

    private final JComboBox<String> methodBox =
        new JComboBox<>(new String[]{"Credit Card", "PayPal"});

    private final JTextField numberField = new JTextField(18);
    private final JTextField expiryField = new JTextField(6);

    private Payment result;

    public static Payment show(Component parent, double amount) {

        PaymentDialog dialog = new PaymentDialog(
            SwingUtilities.getWindowAncestor(parent),
            amount
        );

        dialog.setVisible(true);

        return dialog.result;
    }

    private PaymentDialog(Window owner, double amount) {

        super(owner, "Payment", Dialog.ModalityType.APPLICATION_MODAL);

        this.amount = amount;

        JLabel total = new JLabel(
            String.format("Total due: $%.2f", amount)
        );

        total.setFont(
            total.getFont().deriveFont(Font.BOLD, 15f)
        );

        JPanel form = new JPanel(new GridBagLayout());

        Ui.addRow(form, 0, "Method:", methodBox);
        Ui.addRow(form, 1, "Card number (16 digits):", numberField);
        Ui.addRow(form, 2, "Expiry (MM/YY):", expiryField);

        JLabel note = new JLabel(
            "Simulation only: no real payment is processed."
        );

        note.setFont(
            note.getFont().deriveFont(Font.ITALIC, 11f)
        );

        JButton pay = new JButton("Pay");
        JButton cancel = new JButton("Cancel");

        pay.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttons.add(cancel);
        buttons.add(pay);

        JPanel content = new JPanel(new BorderLayout(8, 8));

        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(total, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout());

        middle.add(form, BorderLayout.CENTER);
        middle.add(note, BorderLayout.SOUTH);

        content.add(middle, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getRootPane().setDefaultButton(pay);

        pack();
        setLocationRelativeTo(owner);
    }

    private void submit() {

        String number = numberField.getText()
            .replaceAll("[\\s-]", "");

        if (!number.matches("\\d{16}")) {

            Ui.error(
                this,
                "Card number must be exactly 16 digits."
            );

            return;
        }

        LocalDate expiry;

        try {

            expiry = YearMonth.parse(
                expiryField.getText().trim(),
                EXPIRY_FORMAT
            ).atEndOfMonth();

        } catch (DateTimeParseException ex) {

            Ui.error(
                this,
                "Please enter the expiry date as MM/YY, e.g. 08/29."
            );

            return;
        }

        if (expiry.isBefore(LocalDate.now())) {

            Ui.error(
                this,
                "Payment failed: the card has expired."
            );

            return;
        }

        String method = (String) methodBox.getSelectedItem();

        Payment payment;

        // Select the appropriate payment strategy
        if ("Credit Card".equals(method)) {

            payment = new CreditCardPayment(
                amount,
                number,
                expiry
            );

        } else if ("PayPal".equals(method)) {

            payment = new PayPalPayment(
                amount,
                number,
                expiry
            );

        } else {

            Ui.error(this, "Invalid payment method.");
            return;
        }

        // Execute the selected payment strategy
        if (!payment.process()) {

            Ui.error(
                this,
                "Payment failed. Please check your payment details."
            );

            return;
        }

        result = payment;

        numberField.setText("");
        expiryField.setText("");

        dispose();
    }
}
