package api;

import model.*;
import service.*;

import java.util.*;

public class HotelResource {

    private static final HotelResource instance = new HotelResource();

    private final CustomerService customerService = CustomerService.getInstance();
    private final ReservationService reservationService = ReservationService.getInstance();

    public static HotelResource getInstance() {
        return instance;
    }

    public Customer getCustomer(String email) {
        return customerService.getCustomer(email);
    }

    public void createACustomer(String email,
                                String firstName,
                                String lastName) {

        customerService.addCustomer(email, firstName, lastName);
    }

    public IRoom getRoom(String roomNumber) {
        return reservationService.getRoom(roomNumber);
    }

    public Reservation bookARoom(String email,
                                 IRoom room,
                                 Date checkIn,
                                 Date checkOut) {

        Customer customer = customerService.getCustomer(email);

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer account does not exist. Please create an account first."
            );
        }

        return reservationService.reserveRoom(customer, room, checkIn, checkOut);
    }

    public Collection<Reservation> getCustomersReservations(String email) {

        Customer customer = customerService.getCustomer(email);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return reservationService.getCustomersReservation(customer);
    }

    public Collection<IRoom> findARoom(Date checkIn,
                                       Date checkOut) {

        return reservationService.findRooms(checkIn, checkOut);
    }
}