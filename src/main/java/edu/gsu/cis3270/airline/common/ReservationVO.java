package edu.gsu.cis3270.airline.common;

import edu.gsu.cis3270.airline.model.Reservation;

import java.util.ArrayList;

// Stores reservation requests and reservation results
public class ReservationVO extends VO {

    private int flightId;
    private int reservationId;

    private ArrayList<Reservation> reservations =
            new ArrayList<>();

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public ArrayList<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(
            ArrayList<Reservation> reservations) {

        this.reservations = reservations;
    }
}
