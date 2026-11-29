package src.business;

import java.time.LocalDate;

public class SearchCriteria {
    private String origin;
    private String destination;
    private LocalDate date;
    private String airline;

    public SearchCriteria(String origin, String destination,
                          LocalDate date, String airline) {
        this.origin = origin.trim();
        this.destination = destination.trim();
        this.date = date;

        // Airline is optional
        if (airline == null || airline.isBlank()) {
            this.airline = null;
        } else {
            this.airline = airline.trim();
        }
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getAirline() {
        return airline;
    }
}