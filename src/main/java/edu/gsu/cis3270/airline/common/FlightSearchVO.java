package edu.gsu.cis3270.airline.common;

import edu.gsu.cis3270.airline.model.Flight;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

// Stores flight search criteria and search results
public class FlightSearchVO extends VO {

    private String fromCity = "";
    private String toCity = "";
    private LocalDate departureDate;
    private LocalTime departureTime;
    private ArrayList<Flight> flights = new ArrayList<>();

    public String getFromCity() {
        return fromCity;
    }

    public void setFromCity(String fromCity) {
        this.fromCity = fromCity;
    }

    public String getToCity() {
        return toCity;
    }

    public void setToCity(String toCity) {
        this.toCity = toCity;
    }

    public LocalDate getDepartureDate() {
        return departureDate;
    }

    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }

    public void setFlights(ArrayList<Flight> flights) {
        this.flights = flights;
    }
}
