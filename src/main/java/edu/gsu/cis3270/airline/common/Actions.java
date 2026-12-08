package edu.gsu.cis3270.airline.common;

public class Actions {

    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_REGISTER = "REGISTER";
    public static final String ACTION_GET_QUESTION = "GET_QUESTION";
    public static final String ACTION_RESET_PASSWORD = "RESET_PASSWORD";
    // Tells BizLogic to run a flight search (set by FlightSearchController)
    public static final String ACTION_SEARCH_FLIGHTS = "SEARCH_FLIGHTS";
    // Tells BizLogic to book a selected flight (set by FlightSearchController)
    public static final String ACTION_BOOK_FLIGHT = "BOOK_FLIGHT";
    // Tells BizLogic to load the logged-in user's reservations (set by ReservationsController)
    public static final String ACTION_VIEW_RESERVATIONS = "VIEW_RESERVATIONS";
    // Tells BizLogic to cancel a selected reservation (set by ReservationsController)
    public static final String ACTION_CANCEL_RESERVATION = "CANCEL_RESERVATION";


    public static final String ACTION_ADD_FLIGHT = "ADD_FLIGHT";
    public static final String ACTION_UPDATE_FLIGHT = "UPDATE_FLIGHT";
    public static final String ACTION_DELETE_FLIGHT = "DELETE_FLIGHT";

}