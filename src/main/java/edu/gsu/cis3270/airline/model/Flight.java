package edu.gsu.cis3270.airline.model;

// LocalDateTime stores a date and a time together (for example 2026-12-15T08:30)
import java.time.LocalDateTime;

/**
 * Represents a single flight in the airline reservation system.
 * A Flight stores its route, schedule, seat capacity, and ticket price.
 * Fields are private and can only be read through getter methods.
 */
public class Flight {

    // ----- Fields -----
    // All fields are private (encapsulation): other classes cannot read or
    // change them directly and must use the getter methods below.
    // Each field matches a column in the "flights" database table.

    private int flightId;                 // unique ID from the database (flight_id)
    private String flightNumber;          // airline flight number, e.g. "DL123"
    private String fromCity;              // city the flight departs from
    private String toCity;                // city the flight arrives in
    private LocalDateTime departureTime;  // date and time of departure
    private LocalDateTime arrivalTime;    // date and time of arrival
    private int capacity;                 // total number of seats on the flight
    private double price;                 // ticket price in US dollars

    /**
     * Creates a new Flight with all of its details.
     *
     * @param flightId      unique ID of the flight (matches the database record)
     * @param flightNumber  airline flight number, for example "DL123"
     * @param fromCity      departure city
     * @param toCity        arrival city
     * @param departureTime date and time the flight departs
     * @param arrivalTime   date and time the flight arrives
     * @param capacity      total number of seats on the flight
     * @param price         ticket price in US dollars
     */
    public Flight(int flightId, String flightNumber,
                  String fromCity, String toCity,
                  LocalDateTime departureTime,
                  LocalDateTime arrivalTime,
                  int capacity, double price) {

        // "this.field" refers to the object's field; the name on the right
        // is the constructor parameter with the same name.
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.capacity = capacity;
        this.price = price;
    }

    // ----- Getter methods -----
    // Getters let other classes read a field's value without changing it.
    // There are no setters, so a Flight cannot be modified after it is created.
    // The JavaFX table in FlightSearchController also uses these getters
    // (through PropertyValueFactory) to fill each column, so their names
    // must not change.

    // Returns the flight's unique database ID
    public int getFlightId() {
        return flightId;
    }

    // Returns the airline flight number, e.g. "DL123"
    public String getFlightNumber() {
        return flightNumber;
    }

    // Returns the departure city
    public String getFromCity() {
        return fromCity;
    }

    // Returns the arrival city
    public String getToCity() {
        return toCity;
    }

    // Returns the date and time the flight departs
    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    // Returns the date and time the flight arrives
    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    // Returns the total number of seats on the flight
    public int getCapacity() {
        return capacity;
    }

    // Returns the ticket price in US dollars
    public double getPrice() {
        return price;
    }
}
