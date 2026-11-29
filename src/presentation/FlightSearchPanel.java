package src.presentation;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import src.business.Flight;
import src.business.FlightSearchController;
import src.business.SearchCriteria;

/**
 * Search form + results table.
 *
 * Booking mode: new FlightSearchPanel("Book Selected Flight", flight -> ...)
 * runs the controller's select -> confirm flow and calls the callback once
 * confirmed.
 * Browse mode: new FlightSearchPanel(null, null) + setSelectionListener(...)
 * just lists flights (schedule view / admin picker).
 */
public class FlightSearchPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = { "Flight #", "Airline", "From", "To", "Date", "Time", "Price", "Seats" };

    private final FlightSearchController controller;
    private final JTextField originField = new JTextField(10);
    private final JTextField destinationField = new JTextField(10);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField airlineField = new JTextField(10);
    private final JLabel statusLabel = new JLabel("Enter origin, destination and date to search.");
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private List<Flight> results = new ArrayList<>();
    private SearchCriteria lastCriteria;
    private Consumer<Flight> selectionListener;

    public FlightSearchPanel(String actionText, Consumer<Flight> onConfirmed) {
        controller = new FlightSearchController(onConfirmed != null ? onConfirmed : f -> {
        });
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // --- search form
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        form.add(new JLabel("From:"));
        form.add(originField);
        form.add(new JLabel("To:"));
        form.add(destinationField);
        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);
        form.add(new JLabel("Airline (optional):"));
        form.add(airlineField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        form.add(searchButton);
        add(form, BorderLayout.NORTH);

        // --- results
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && selectionListener != null) {
                selectionListener.accept(getSelectedFlight());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.add(statusLabel, BorderLayout.WEST);
        if (actionText != null) {
            JButton action = new JButton(actionText);
            action.addActionListener(e -> chooseSelected());
            footer.add(action, BorderLayout.EAST);
        }
        add(footer, BorderLayout.SOUTH);
        // Refresh flight availability whenever the panel becomes visible
        addComponentListener(new java.awt.event.ComponentAdapter() {

            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                repeatLastSearch();
            }
        });
    }

    public void setSelectionListener(Consumer<Flight> listener) {
        this.selectionListener = listener;
    }

    public Flight getSelectedFlight() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0)
            return null;
        return results.get(table.convertRowIndexToModel(viewRow));
    }

    /** Refresh flight information from the database. */
    public void refreshTable() {
        repeatLastSearch();
    }

    /** Re-run the last successful search. */
    public void repeatLastSearch() {

        if (lastCriteria == null) {
            return;
        }

        try {

            results = controller.searchFlights(lastCriteria);

            fillTable();

            statusLabel.setText(
                    results.isEmpty()
                            ? "No matching flights found."
                            : results.size() + " flight(s) found.");

        } catch (IllegalArgumentException | SQLException ex) {

            results = new ArrayList<>();

            fillTable();

            statusLabel.setText(
                    "Could not refresh flights: " + ex.getMessage());
        }
    }

    private void search() {
        try {
            LocalDate date = LocalDate.parse(
                    dateField.getText().trim());

            SearchCriteria criteria = new SearchCriteria(
                    originField.getText(),
                    destinationField.getText(),
                    date,
                    airlineField.getText());

            results = controller.searchFlights(criteria);

            lastCriteria = criteria;

            fillTable();

            statusLabel.setText(
                    results.isEmpty()
                            ? "No matching flights found. Please try again."
                            : results.size() + " flight(s) found.");

        } catch (DateTimeParseException ex) {

            Ui.error(
                    this,
                    "Please enter the date as YYYY-MM-DD, e.g. "
                            + LocalDate.now().plusDays(7) + ".");

        } catch (IllegalArgumentException ex) {

            Ui.error(this, ex.getMessage());

        } catch (SQLException ex) {

            Ui.error(this, "Database error: " + ex.getMessage());
        }
    }

    private void chooseSelected() {
        Flight picked = getSelectedFlight();
        if (picked == null) {
            Ui.info(this, "Please select a flight first.");
            return;
        }
        try {
            Flight selected = controller.selectFlight(picked);
            if (selected == null) {
                Ui.info(this, "That flight has no available seats. Please select another.");
                return;
            }
            String details = String.format(
                    "Flight %s (%s)%n%s to %s%nDate: %s   Time: %s%nSeats available: %d%nPrice: $%.2f%n%nConfirm this flight?",
                    selected.getFlightNumber(), selected.getAirline(),
                    selected.getOrigin(), selected.getDestination(),
                    selected.getDate(), selected.getTime(),
                    selected.getAvailableSeats(), selected.getPrice());

            int answer = JOptionPane.showConfirmDialog(this, details, "Flight Details",
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                controller.confirmFlight(selected); // hands the flight to the callback
            } else {
                controller.declineSelection();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void fillTable() {
        model.setRowCount(0);
        for (Flight f : results) {
            model.addRow(new Object[] {
                    f.getFlightNumber(), f.getAirline(), f.getOrigin(), f.getDestination(),
                    f.getDate(), f.getTime(), String.format("$%.2f", f.getPrice()), f.getAvailableSeats() });
        }
    }
}
