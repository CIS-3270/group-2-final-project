package edu.gsu.cis3270.airline.model;

import java.time.LocalDateTime;

/**
 * Represents a single flight in the airline reservation system.
 * A Flight stores its route, schedule, seat capacity, and ticket price.
 * Fields are private and can only be read through getter methods.
 */
public class Flight {

    private int flightId;
    private String flightNumber;
    private String fromCity;
    private String toCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private int capacity;
    private double price;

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

        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.capacity = capacity;
        this.price = price;
    }

    public int getFlightId() {
        return flightId;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getFromCity() {
        return fromCity;
    }

    public String getToCity() {
        return toCity;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getPrice() {
        return price;
    }
}
