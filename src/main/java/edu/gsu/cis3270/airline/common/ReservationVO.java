package edu.gsu.cis3270.airline.common;

import edu.gsu.cis3270.airline.model.Reservation;

import java.util.ArrayList;

// Value Object (VO) that carries reservation requests and results across layers
// (UI Controller -> Facade -> BizLogic -> ReservationDB -> back to UI).
// Extends VO (inheritance) so it inherits action, operationResult, and responseMessage,
// and can pass polymorphically through Facade.process(VO) without changing Facade.
public class ReservationVO extends VO {

    // Target flight ID populated by FlightSearchController when booking a flight
    private int flightId;

    // Target reservation ID populated by ReservationsController when cancelling a booking
    private int reservationId;

    // Resizable list populated by BizLogic with the logged-in user's reservations;
    // initialized to an empty ArrayList to prevent NullPointerException
    private ArrayList<Reservation> reservations =
            new ArrayList<>();

    // Returns the flight ID to book
    public int getFlightId() {
        return flightId;
    }

    // Sets the flight ID to book ("this." refers to this object's private field)
    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    // Returns the reservation ID to cancel
    public int getReservationId() {
        return reservationId;
    }

    // Sets the reservation ID to cancel
    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    // Returns the list of reservations fetched from the database
    public ArrayList<Reservation> getReservations() {
        return reservations;
    }

    // Stores the reservations list returned by ReservationDB.getReservations()
    public void setReservations(
            ArrayList<Reservation> reservations) {

        this.reservations = reservations;
    }
}
