
package src.business;

import java.util.Scanner;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.sql.SQLException;

public class FlightSearchTest {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        FlightSearchController controller =
            new FlightSearchController(flight -> {
                System.out.println("\nProceeding to booking...");
                System.out.println("Selected flight ID: "
                    + flight.getFlightId());
            });

        List<Flight> flights;

        System.out.println("=== FLIGHT SEARCH TEST ===");

        // Loop until matching flights are found
        while (true) {

            System.out.print("\nEnter origin: ");
            String origin = scanner.nextLine();

            System.out.print("Enter destination: ");
            String destination = scanner.nextLine();

            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = scanner.nextLine();

            System.out.print("Enter airline (optional): ");
            String airline = scanner.nextLine();

            try {

                SearchCriteria criteria = new SearchCriteria(
                    origin,
                    destination,
                    LocalDate.parse(date.trim()),
                    airline
                );

                flights = controller.searchFlights(criteria);

                if (flights.isEmpty()) {
                    System.out.println("No matching flights found.");
                    System.out.println("Please try again.");
                } else {
                    break;
                }

            } catch (DateTimeParseException e) {

                System.out.println("Invalid date format.");

            } catch (IllegalArgumentException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println("Database error: "
                    + e.getMessage());
                scanner.close();
                return;
            }
        }

        // Loop until an available flight is confirmed
        while (true) {

            System.out.println("\n=== MATCHING FLIGHTS ===");

            for (int i = 0; i < flights.size(); i++) {
                System.out.println((i + 1) + ". " + flights.get(i));
            }

            System.out.print("\nSelect a flight (0 to exit): ");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
                continue;
            }

            if (choice == 0) {
                break;
            }

            if (choice < 1 || choice > flights.size()) {
                System.out.println("Invalid flight selection.");
                continue;
            }

            Flight flight = flights.get(choice - 1);

            Flight selectedFlight = controller.selectFlight(flight);

            if (selectedFlight == null) {
                System.out.println("No available seats on this flight.");
                System.out.println("Please select another flight.");
                continue;
            }

            System.out.println("\n=== FLIGHT DETAILS ===");

            System.out.println("Flight ID: "
                + selectedFlight.getFlightId());

            System.out.println("Airline: "
                + selectedFlight.getAirline());

            System.out.println("Origin: "
                + selectedFlight.getOrigin());

            System.out.println("Destination: "
                + selectedFlight.getDestination());

            System.out.println("Date: "
                + selectedFlight.getDate());

            System.out.println("Time: "
                + selectedFlight.getTime());

            System.out.println("Available seats: "
                + selectedFlight.getAvailableSeats());

            System.out.printf("Price: $%.2f%n",
                selectedFlight.getPrice());

            System.out.print("\nConfirm selection? (y/n): ");

            String confirmation = scanner.nextLine().trim();

            if (confirmation.equalsIgnoreCase("y")) {

                controller.confirmFlight(selectedFlight);

                System.out.println("Flight successfully confirmed.");
                break;

            } else {

                controller.declineSelection();

                System.out.println("Selection declined.");
                System.out.println("Returning to flight list...");
            }
        }

        scanner.close();
        System.out.println("\nTest complete.");
    }
}
