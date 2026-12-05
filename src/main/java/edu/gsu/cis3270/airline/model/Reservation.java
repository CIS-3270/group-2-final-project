package edu.gsu.cis3270.airline.model;

import java.time.LocalDateTime;

/**
 * Represents a customer's flight reservation in the airline reservation system.
 * A Reservation links a user to a booked Flight and records when the booking was made.
 * It uses a HAS-A relationship by holding a Flight object instead of duplicating flight details.
 */
public class Reservation {

    private int reservationId;
    private int userId;
    private Flight flight; // HAS-A relationship: each Reservation holds a reference to a Flight
    private LocalDateTime bookingDate;

    /**
     * Creates a new Reservation linking a user to a specific Flight.
     *
     * @param reservationId unique ID of the reservation (matches the database record)
     * @param userId        ID of the user who booked the reservation
     * @param flight        the Flight object associated with this reservation
     * @param bookingDate   date and time when the reservation was created
     */
    public Reservation(int reservationId, int userId,
                       Flight flight,
                       LocalDateTime bookingDate) {

        this.reservationId = reservationId;
        this.userId = userId;
        this.flight = flight;
        this.bookingDate = bookingDate;
    }

    public int getReservationId() {
        return reservationId;
    }

    public int getUserId() {
        return userId;
    }

    public Flight getFlight() {
        return flight;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }

    // Convenience getters that retrieve flight details through the associated Flight object
    public int getFlightId() {
        return flight.getFlightId();
    }

    public String getFlightNumber() {
        return flight.getFlightNumber();
    }

    public String getFromCity() {
        return flight.getFromCity();
    }

    public String getToCity() {
        return flight.getToCity();
    }

    public LocalDateTime getDepartureTime() {
        return flight.getDepartureTime();
    }

    public LocalDateTime getArrivalTime() {
        return flight.getArrivalTime();
    }

    public double getPrice() {
        return flight.getPrice();
    }
}
