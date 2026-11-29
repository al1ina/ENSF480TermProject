package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Simulated payment entry. Nothing is really charged.

public class PaymentDialog extends JDialog {

    /** What the user paid with. */
    public static final class Result {
        public final int paymentId;
        public final String method;
        public final double amount;
        public final String maskedCard;
        Result(int paymentId, String method, double amount, String maskedCard) {
            this.paymentId = paymentId; this.method = method; this.amount = amount; this.maskedCard = maskedCard;
        }
    }

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter.ofPattern("MM/yy");

    private final int paymentId;
    private final double amount;
    private final JComboBox<String> methodBox = new JComboBox<>(new String[]{"Credit Card", "PayPal"});
    private final JTextField numberField = new JTextField(18);
    private final JTextField expiryField = new JTextField(6);
    private Result result;

    public static Result show(Component parent, double amount, int paymentId) {
        PaymentDialog dialog = new PaymentDialog(SwingUtilities.getWindowAncestor(parent), amount, paymentId);
        dialog.setVisible(true); // blocks (modal)
        return dialog.result;
    }

    private PaymentDialog(Window owner, double amount, int paymentId) {
        super(owner, "Payment", Dialog.ModalityType.APPLICATION_MODAL);
        this.amount = amount;
        this.paymentId = paymentId;

        JLabel total = new JLabel(String.format("Total due: $%.2f", amount));
        total.setFont(total.getFont().deriveFont(Font.BOLD, 15f));

        JPanel form = new JPanel(new GridBagLayout());
        Ui.addRow(form, 0, "Method:", methodBox);
        Ui.addRow(form, 1, "Card number (16 digits):", numberField);
        Ui.addRow(form, 2, "Expiry (MM/YY):", expiryField);

        JLabel note = new JLabel("Simulation only: no real payment is processed.");
        note.setFont(note.getFont().deriveFont(Font.ITALIC, 11f));

        JButton pay = new JButton("Pay");
        JButton cancel = new JButton("Cancel");
        pay.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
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
        getRootPane().setDefaultButton(pay);
        pack();
        setLocationRelativeTo(owner);
    }

    private void submit() {
        String number = numberField.getText().replaceAll("[\\s-]", "");
        if (!number.matches("\\d{16}")) {
            Ui.error(this, "Card number must be exactly 16 digits.");
            return;
        }

        LocalDate expiry;
        try {
            expiry = YearMonth.parse(expiryField.getText().trim(), EXPIRY_FORMAT).atEndOfMonth();
        } catch (DateTimeParseException ex) {
            Ui.error(this, "Please enter the expiry date as MM/YY, e.g. 08/29.");
            return;
        }

        if (expiry.isBefore(LocalDate.now())) {
            Ui.error(this, "Payment failed: the card has expired.");
            return;
        }
        result = new Result(paymentId, (String) methodBox.getSelectedItem(), amount,
                "**** " + number.substring(12));
        dispose();
    }
}
