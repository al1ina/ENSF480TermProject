package src.business;

import src.data.FlightData;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class FlightSearchController {

    private FlightData flightData;
    private Flight selectedFlight;
    private Consumer<Flight> bookingAction;

    public FlightSearchController(Consumer<Flight> bookingAction) {
        this.flightData = new FlightData();
        this.bookingAction = bookingAction;
    }

    public List<Flight> searchFlights(SearchCriteria criteria)
            throws SQLException {

        selectedFlight = null;

        // Validate before accessing the database
        validateCriteria(criteria);

        return flightData.findFlights(criteria);
    }

    private void validateCriteria(SearchCriteria criteria) {

        if (criteria.getOrigin().isBlank()) {
            throw new IllegalArgumentException(
                "Please enter an origin."
            );
        }

        if (criteria.getDestination().isBlank()) {
            throw new IllegalArgumentException(
                "Please enter a destination."
            );
        }

        if (criteria.getOrigin().equalsIgnoreCase(
                criteria.getDestination())) {

            throw new IllegalArgumentException(
                "Origin and destination cannot be the same."
            );
        }

        if (criteria.getDate() == null) {
            throw new IllegalArgumentException(
                "Please enter a valid date."
            );
        }

        if (criteria.getDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Flight date cannot be in the past."
            );
        }
    }

    public Flight selectFlight(Flight flight) {

        selectedFlight = null;

        if (flight == null) {
            throw new IllegalArgumentException(
                "Please select a flight."
            );
        }

        int availableSeats = flight.getAvailableSeats();
        double price = flight.getPrice();

        if (availableSeats <= 0) {
            return null;
        }

        selectedFlight = flight;

        return selectedFlight;
    }

    public Flight confirmFlight(Flight flight) {

        if (flight == null || flight != selectedFlight) {
            throw new IllegalArgumentException(
                "No valid flight has been selected."
            );
        }

        if (flight.getAvailableSeats() <= 0) {
            throw new IllegalStateException(
                "This flight has no available seats."
            );
        }

        proceedToBooking(flight);

        selectedFlight = null;

        return flight;
    }

    public void declineSelection() {
        selectedFlight = null;
    }

    private void proceedToBooking(Flight flight) {

        // Pass the selected flight to the booking functionality
        bookingAction.accept(flight);
    }
}