
package src.presentation;

import java.awt.Component;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.GridLayout;

import src.business.Flight;

public class SeatSelectionDialog {

    public static Integer show(Component parent,
                               Session session,
                               Flight flight) {

        List<Integer> availableSeats =
            session.getAvailableSeats(flight);

        if (availableSeats.isEmpty()) {

            JOptionPane.showMessageDialog(
                parent,
                "There are no available seats on this flight.",
                "Flight Full",
                JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        JComboBox<Integer> seatSelector =
            new JComboBox<>(
                availableSeats.toArray(new Integer[0])
            );

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));

        panel.add(new JLabel(
            "Flight: " + flight.getFlightNumber()
        ));

        panel.add(new JLabel(
            "Airline: " + flight.getAirline()
        ));

        panel.add(new JLabel(
            "From: " + flight.getOrigin()
        ));

        panel.add(new JLabel(
            "To: " + flight.getDestination()
        ));

        panel.add(new JLabel(
            "Date: " + flight.getDate()
        ));

        panel.add(new JLabel(
            "Price: $" + String.format("%.2f", flight.getPrice())
        ));

        panel.add(new JLabel(
            "Available seats: " + availableSeats.size()
        ));

        panel.add(new JLabel("Select your seat:"));

        panel.add(seatSelector);

        int result = JOptionPane.showConfirmDialog(
            parent,
            panel,
            "Seat Selection",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        return (Integer) seatSelector.getSelectedItem();
    }
}
