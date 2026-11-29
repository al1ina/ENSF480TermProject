package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import src.business.Customer;
import src.business.Flight;
import src.business.Reservation;

public class CustomerView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final JTabbedPane tabs = new JTabbedPane();
    private final FlightSearchPanel searchPanel;

    public CustomerView(Customer customer, Session session, Runnable onLogout) {
        this.session = session;
        setLayout(new BorderLayout());
        add(Ui.header("Welcome, " + customer.getName(), onLogout), BorderLayout.NORTH);

        searchPanel = new FlightSearchPanel("Book Selected Flight", this::startBooking);
        tabs.addTab("Search & Book", searchPanel);
        tabs.addTab("My Reservations", new ReservationsPanel(session, false));
        tabs.addTab("Promotions", buildPromotionPanel());
        add(tabs, BorderLayout.CENTER);

        // Spec: customers get promotion news on the first day of each month.
        if (LocalDate.now().getDayOfMonth() == 1) {
            SwingUtilities.invokeLater(() -> {
                tabs.setSelectedIndex(2);
                Ui.info(this, "New this month: check the Promotions tab!");
            });
        }
    }

    /** Called by the search panel once the customer confirms a flight. */
    private void startBooking(Flight flight) {
        PaymentDialog.Result payment = PaymentDialog.show(this, flight.getPrice(), session.nextPaymentId());
        if (payment == null) {
            Ui.info(this, "Booking cancelled. You have not been charged.");
            return;
        }
        try {
            Reservation reservation = session.book(flight);
            searchPanel.refreshTable();   // seat count dropped by one
            Ui.info(this, reservation.generateConfirmation()
                    + String.format("%nPaid: $%.2f by %s (%s)", payment.amount, payment.method, payment.maskedCard));
            tabs.setSelectedIndex(1);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            Ui.error(this, "Could not complete the booking: " + ex.getMessage());
        }
    }

    /**
     * TODO: PromotionNews has no getters yet, so the news text can't be shown.
     * When it does, load this month's news and put its title/details in the text area.
     */
    private JPanel buildPromotionPanel() {
        JTextArea text = new JTextArea("Monthly promotion news will appear here.");
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(text.getFont().deriveFont(14f));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.add(new JScrollPane(text), BorderLayout.CENTER);
        return panel;
    }
}
