package src.business;
import java.time.LocalDate;

public class Flight {
    private int flightId;
    private int availableSeats;
    private String airline;
    private LocalDate date;
    private String origin;
    private String destination;
    private double price;
    private String time;

    public Flight(int flightId, String airline, String origin, String destination, LocalDate date, String time) {
        this(flightId, airline, origin, destination, date, time, 0);
    }

    public Flight(int flightId, String airline, String origin, String destination, LocalDate date, String time, int availableSeats) {
        this.flightId = flightId;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.date = date;
        this.time = time;
        this.availableSeats = availableSeats;
    }
    public int getAvaliableSeats() {
        return availableSeats;
    }
    public int getFlightId() {
        return flightId;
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

}
