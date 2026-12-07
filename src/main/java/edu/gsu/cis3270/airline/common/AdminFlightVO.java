package edu.gsu.cis3270.airline.common;

import edu.gsu.cis3270.airline.model.Flight;

// Stores administrator flight management requests
public class AdminFlightVO extends VO {

    private int flightId;
    private Flight flight;

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public Flight getFlight() {
        return flight;
    }

    public void setFlight(Flight flight) {
        this.flight = flight;
    }
}
