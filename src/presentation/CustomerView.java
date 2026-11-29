
package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import src.business.Customer;
import src.business.Flight;
import src.business.Payment;
import src.business.Reservation;

public class CustomerView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Session session;
    private final JTabbedPane tabs = new JTabbedPane();
    private final FlightSearchPanel searchPanel;

    public CustomerView(Customer customer, Session session, Runnable onLogout) {
        this.session = session;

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

    /**
     * Promotion display will be connected to the promotion
     * business classes during the next implementation phase.
     */
    private JPanel buildPromotionPanel() {

        JTextArea text = new JTextArea(
            "Monthly promotion news will appear here."
        );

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
