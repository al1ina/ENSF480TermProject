package src.business;
import java.time.LocalDate;

public class Flight {
    private int flightId;
    private String flightNumber;
    private int availableSeats;
    private String airline;
    private LocalDate date;
    private String origin;
    private String destination;
    private double price;
    private String time;

    public Flight(int flightId, String flightNumber, String airline,
                  String origin, String destination,
                  LocalDate date, String time,
                  double price, int availableSeats) {

        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.date = date;
        this.time = time;
        this.price = price;
        this.availableSeats = availableSeats;
    }

    // Original constructor for compatibility
    public Flight(int flightId, String airline,
                String origin, String destination,
                LocalDate date, String time) {

        this(flightId, "", airline, origin, destination,
            date, time, 0.0, 0);
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public int getFlightId() {
        return flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getAirline() {
        return airline;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getPrice() {
        return price;
    }

    public String getDestination() {
        return destination;
    }

    public String getOrigin() {
        return origin;
    }

    public String getTime() {
        return time;
    }

    public void releaseSeat() {
        availableSeats++;
    }
    public boolean hasAvailableSeats() {
        return availableSeats > 0;
    }
    public void reserveSeat() {
        if (!hasAvailableSeats()) {
            throw new IllegalStateException("Flight is full");
        }
        availableSeats--;
    }

    @Override
    public String toString() {
        return String.format(
            "%s | %s | %s to %s | %s %s | $%.2f | %d seats",
            flightNumber, airline, origin, destination,
            date, time, price, availableSeats
        );
    }

}