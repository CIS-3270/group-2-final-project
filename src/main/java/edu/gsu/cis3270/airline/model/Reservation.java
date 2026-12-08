package edu.gsu.cis3270.airline.model;

import java.time.LocalDateTime;

/**
 * Represents a customer's flight reservation in the airline reservation system.
 * A Reservation links a user to a booked Flight and records when the booking was made.
 * It uses a HAS-A relationship by holding a Flight object instead of duplicating flight details.
 */
public class Reservation {

    // Private fields implement encapsulation: outside classes cannot modify these values directly
    private int reservationId;
    private int userId;
    private Flight flight; // HAS-A relationship: each Reservation holds a reference to a Flight instead of duplicating flight fields
    private LocalDateTime bookingDate; // LocalDateTime stores date + time without a time zone (matches MySQL DATETIME)

    /**
     * Creates a new Reservation linking a user to a specific Flight.
     * Requiring all four values guarantees every Reservation starts in a complete, valid state.
     *
     * @param reservationId unique ID of the reservation (matches the database record)
     * @param userId        ID of the user who booked the reservation
     * @param flight        the Flight object associated with this reservation
     * @param bookingDate   date and time when the reservation was created
     */
    public Reservation(int reservationId, int userId,
                       Flight flight,
                       LocalDateTime bookingDate) {

        // "this." distinguishes each private instance field from the constructor parameter of the same name
        this.reservationId = reservationId;
        this.userId = userId;
        this.flight = flight;
        this.bookingDate = bookingDate;
    }

    // Read-only getters (no setters) protect reservation data after it is loaded from the database

    // Returns the reservation's primary key ID (used when displaying rows and cancelling bookings)
    public int getReservationId() {
        return reservationId;
    }

    // Returns the ID of the customer who owns this reservation
    public int getUserId() {
        return userId;
    }

    // Returns the linked Flight object (used by ReservationsController to populate flight columns)
    public Flight getFlight() {
        return flight;
    }

    // Returns the date and time when the reservation was booked
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    // Delegated convenience getters: retrieve flight details through Flight's public getters
    // so Flight stays the single source of truth and its private fields remain encapsulated

    // Returns the associated flight's database ID
    public int getFlightId() {
        return flight.getFlightId();
    }

    // Returns the flight number (for example, "DL101")
    public String getFlightNumber() {
        return flight.getFlightNumber();
    }

    // Returns the flight's departure city
    public String getFromCity() {
        return flight.getFromCity();
    }

    // Returns the flight's destination city
    public String getToCity() {
        return flight.getToCity();
    }

    // Returns the flight's scheduled departure date and time
    public LocalDateTime getDepartureTime() {
        return flight.getDepartureTime();
    }

    // Returns the flight's scheduled arrival date and time
    public LocalDateTime getArrivalTime() {
        return flight.getArrivalTime();
    }

    // Returns the flight's ticket price
    public double getPrice() {
        return flight.getPrice();
    }
}
