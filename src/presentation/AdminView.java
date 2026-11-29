package src.presentation;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

import src.business.Flight;
import src.business.SystemAdministrator;

/** Admin screen: search for flights on top, add / update / delete them with the form below. */
public class AdminView extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SystemAdministrator admin;
    private final FlightSearchPanel searchPanel = new FlightSearchPanel(null, null);   // browse only

    private final JTextField idField = new JTextField(8);
    private final JTextField numberField = new JTextField(10);
    private final JTextField airlineField = new JTextField(14);
    private final JTextField originField = new JTextField(14);
    private final JTextField destinationField = new JTextField(14);
    private final JTextField dateField = new JTextField(10);
    private final JTextField timeField = new JTextField(8);
    private final JTextField priceField = new JTextField(8);
    private final JTextField seatsField = new JTextField(8);

    public AdminView(SystemAdministrator admin, Runnable onLogout) {
        this.admin = admin;
        setLayout(new BorderLayout());
        add(Ui.header("System Administrator: " + admin.getName(), onLogout), BorderLayout.NORTH);

        idField.setEditable(false);
        searchPanel.setSelectionListener(this::loadIntoForm);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, searchPanel, buildFormPanel());
        split.setResizeWeight(0.3);
        split.setDividerLocation(250);
        add(split, BorderLayout.CENTER);
    }

    private JComponent buildFormPanel() {
        JPanel fields = new JPanel(new GridBagLayout());
        Ui.addRow(fields, 0, "Flight ID:", idField);
        Ui.addRow(fields, 1, "Flight number:", numberField);
        Ui.addRow(fields, 2, "Airline:", airlineField);
        Ui.addRow(fields, 3, "Origin:", originField);
        Ui.addRow(fields, 4, "Destination:", destinationField);
        Ui.addRow(fields, 5, "Date (YYYY-MM-DD):", dateField);
        Ui.addRow(fields, 6, "Time (HH:MM):", timeField);
        Ui.addRow(fields, 7, "Price:", priceField);
        Ui.addRow(fields, 8, "Seats:", seatsField);

        JButton add = new JButton("Add Flight");
        JButton update = new JButton("Update Selected");
        JButton delete = new JButton("Delete Selected");
        JButton clear = new JButton("Clear Form");
        add.addActionListener(e -> addFlight());
        update.addActionListener(e -> updateFlight());
        delete.addActionListener(e -> deleteFlight());
        clear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(Ui.titled("Flight details (pick a flight above to edit or delete it)", fields), BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return new JScrollPane(panel);
    }

    private void loadIntoForm(Flight f) {
        if (f == null) return;
        idField.setText(String.valueOf(f.getFlightId()));
        numberField.setText(f.getFlightNumber());
        airlineField.setText(f.getAirline());
        originField.setText(f.getOrigin());
        destinationField.setText(f.getDestination());
        dateField.setText(f.getDate().toString());
        timeField.setText(f.getTime());
        priceField.setText(String.valueOf(f.getPrice()));
        seatsField.setText(String.valueOf(f.getAvailableSeats()));
    }

    private void clearForm() {
        for (JTextField f : new JTextField[]{idField, numberField, airlineField, originField,
                destinationField, dateField, timeField, priceField, seatsField}) {
            f.setText("");
        }
    }

    private void addFlight() {
        run("add", false, flight -> {
            admin.addFlight(flight);
            return "Flight added.";
        });
    }

    private void updateFlight() {
        run("update", true, flight -> {
            admin.updateFlight(flight);
            return "Flight #" + flight.getFlightId() + " updated.";
        });
    }

    private void deleteFlight() {
        if (idField.getText().isBlank()) {
            Ui.error(this, "Select a flight from the search results first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete flight " + numberField.getText() + "? This cannot be undone.",
                "Delete Flight", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        run("delete", true, flight -> {
            admin.removeFlight(flight);
            return "Flight deleted.";
        });
    }

    private interface Action { String apply(Flight flight); }

    /** Reads the form, runs the action, and turns every kind of failure into a friendly message. */
    private void run(String verb, boolean needsId, Action action) {
        try {
            Flight flight = readForm(needsId);
            String message = action.apply(flight);
            searchPanel.repeatLastSearch();
            clearForm();
            Ui.info(this, message);
        } catch (NumberFormatException ex) {
            Ui.error(this, "Price and seats must be numbers.");
        } catch (DateTimeParseException ex) {
            Ui.error(this, "Please enter the date as YYYY-MM-DD.");
        } catch (IllegalArgumentException ex) {
            Ui.error(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Ui.error(this, "Could not " + verb + " flight: " + ex.getMessage());
        }
    }

    private Flight readForm(boolean needsId) {
        int id = idField.getText().isBlank() ? 0 : Integer.parseInt(idField.getText().trim());
        if (needsId && id <= 0) {
            throw new IllegalArgumentException("Select a flight from the search results first.");
        }
        String number = required(numberField, "flight number");
        String airline = required(airlineField, "airline");
        String origin = required(originField, "origin");
        String destination = required(destinationField, "destination");
        String time = required(timeField, "time");
        LocalDate date = LocalDate.parse(required(dateField, "date"));
        double price = Double.parseDouble(required(priceField, "price"));
        int seats = Integer.parseInt(required(seatsField, "seats"));

        if (origin.equalsIgnoreCase(destination)) {
            throw new IllegalArgumentException("Origin and destination cannot be the same.");
        }
        if (price < 0 || seats < 0) {
            throw new IllegalArgumentException("Price and seats cannot be negative.");
        }
        return new Flight(id, number, airline, origin, destination, date, time, price, seats);
    }

    private String required(JTextField field, String name) {
        String text = field.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Please enter the " + name + ".");
        }
        return text;
    }
}
