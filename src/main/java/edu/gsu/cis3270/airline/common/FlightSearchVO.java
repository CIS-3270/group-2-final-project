package edu.gsu.cis3270.airline.common;

// Flight is the model class for one flight; search results are stored as Flight objects
import edu.gsu.cis3270.airline.model.Flight;

import java.time.LocalDate;   // a date only (no time), e.g. 2026-12-15
import java.time.LocalTime;   // a time only (no date), e.g. 14:30
import java.util.ArrayList;   // a resizable list that holds the search results

// Stores flight search criteria and search results
//
// "VO" means Value Object: an object that carries data between the layers of
// the program (screen -> Facade -> BizLogic -> database and back).
//
// FlightSearchVO EXTENDS VO (inheritance). It automatically gets everything VO
// already has, such as action, operationResult, and responseMessage, and adds
// the fields needed for a flight search. Because a FlightSearchVO "is a" VO,
// it can be passed to Facade.process(VO vo) like any other VO.
public class FlightSearchVO extends VO {

    // ----- Search criteria (filled in by the search screen) -----

    // City text typed in "From City". Defaults to "" (empty) so a blank
    // field means "any departure city" instead of causing a null error.
    private String fromCity = "";

    // City text typed in "To City". Empty means "any destination".
    private String toCity = "";

    // Date chosen in the date picker. null means "any date".
    private LocalDate departureDate;

    // Earliest departure time typed by the user. null means "any time".
    private LocalTime departureTime;

    // ----- Search results (filled in by BizLogic after the database search) -----

    // List of flights that matched the criteria. Starts as an empty list
    // so the screen never receives null.
    private ArrayList<Flight> flights = new ArrayList<>();

    // ----- Getters and setters -----
    // Setters are used by the screen to store the user's input;
    // getters are used by FlightDB and BizLogic to read it back.

    // Returns the departure city search text
    public String getFromCity() {
        return fromCity;
    }

    // Stores the departure city search text
    public void setFromCity(String fromCity) {
        this.fromCity = fromCity;
    }

    // Returns the destination city search text
    public String getToCity() {
        return toCity;
    }

    // Stores the destination city search text
    public void setToCity(String toCity) {
        this.toCity = toCity;
    }

    // Returns the chosen departure date (or null if none was chosen)
    public LocalDate getDepartureDate() {
        return departureDate;
    }

    // Stores the chosen departure date
    public void setDepartureDate(LocalDate departureDate) {
        this.departureDate = departureDate;
    }

    // Returns the earliest departure time (or null if none was entered)
    public LocalTime getDepartureTime() {
        return departureTime;
    }

    // Stores the earliest departure time
    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    // Returns the list of flights found by the search
    public ArrayList<Flight> getFlights() {
        return flights;
    }

    // Stores the list of flights found by the search (called by BizLogic)
    public void setFlights(ArrayList<Flight> flights) {
        this.flights = flights;
    }
}
