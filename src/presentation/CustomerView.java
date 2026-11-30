
package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import src.business.Customer;
import src.business.Flight;
import src.business.Payment;
import src.business.Reservation;
import src.business.PromotionNews;
import java.util.List;

public class CustomerView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final JTabbedPane tabs = new JTabbedPane();
    private final FlightSearchPanel searchPanel;
    private final Customer customer;

    public CustomerView(Customer customer, Session session, Runnable onLogout) {
        this.session = session;
        this.customer = customer;

        setLayout(new BorderLayout());

        add(Ui.header("Welcome, " + customer.getName(), onLogout),
            BorderLayout.NORTH);

        searchPanel = new FlightSearchPanel(
            "Book Selected Flight",
            this::startBooking
        );

        tabs.addTab("Search & Book", searchPanel);
        tabs.addTab("My Reservations", new ReservationsPanel(session, false));
        tabs.addTab("Promotions", buildPromotionPanel());

        add(tabs, BorderLayout.CENTER);

        // Customers get promotion news on the first day of each month.
        if (LocalDate.now().getDayOfMonth() == 1) {
            SwingUtilities.invokeLater(() -> {
                tabs.setSelectedIndex(2);
                Ui.info(this, "New this month: check the Promotions tab!");
            });
        }
    }

    /** Called by the search panel once the customer confirms a flight. */
    private void startBooking(Flight flight) {

        try {

            // Step 1: Select an available seat
            Integer seatNumber = SeatSelectionDialog.show(
                this,
                session,
                flight
            );

            if (seatNumber == null) {
                return;
            }

            // Step 2: Complete simulated payment
            Payment payment = PaymentDialog.show(
                this,
                flight.getPrice()
            );

            if (payment == null) {

                Ui.info(
                    this,
                    "Booking cancelled. You have not been charged."
                );

                return;
            }

            // Step 3: Persist reservation, seat and payment
            Reservation reservation = session.book(
                flight,
                seatNumber,
                payment
            );

            // Step 4: Retrieve updated flight availability
            searchPanel.repeatLastSearch();

            // Step 5: Display booking confirmation
            Ui.info(
                this,
                reservation.generateConfirmation()
                    + String.format(
                        "%nFlight: %s%nSeat: %d%nPaid: $%.2f%nPayment method: %s",
                        flight.getFlightNumber(),
                        seatNumber,
                        payment.getAmount(),
                        payment.getPaymentType()
                    )
            );

            // Step 6: Open the reservations tab
            tabs.setSelectedIndex(1);

        } catch (IllegalStateException | IllegalArgumentException ex) {

            Ui.error(
                this,
                "Could not complete the booking: " + ex.getMessage()
            );
        }
    }

    private JPanel buildPromotionPanel() {

        JTextArea text = new JTextArea();

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(text.getFont().deriveFont(14f));

        JPanel panel = new JPanel(new BorderLayout(8, 8));

        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.add(new JScrollPane(text), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh Promotions");

        refresh.addActionListener(e -> loadPromotions(text));

        panel.add(refresh, BorderLayout.SOUTH);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == panel) {
                loadPromotions(text);
            }
        });

        loadPromotions(text);

        return panel;
    }

    private void loadPromotions(JTextArea text) {

        try {

            List<PromotionNews> promotions = customer.getPromotions();

            if (promotions.isEmpty()) {
                text.setText("No promotions have been received yet.");
                return;
            }

            StringBuilder content = new StringBuilder();

            for (PromotionNews promotion : promotions) {

                content.append(promotion.getTitle())
                    .append("\n");

                content.append("Month: ")
                    .append(promotion.getMonth())
                    .append("\n");

                content.append(promotion.getDetails())
                    .append("\n\n");

                content.append("------------------------------")
                    .append("\n\n");
            }

            text.setText(content.toString());
            text.setCaretPosition(0);

        } catch (RuntimeException ex) {

            text.setText(
                "Could not load promotions: " + ex.getMessage());
        }
    }

}
