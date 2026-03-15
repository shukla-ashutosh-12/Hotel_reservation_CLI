package service;

import model.*;

import java.util.*;

public class ReservationService {

    private static final ReservationService instance = new ReservationService();

    private final Map<String, IRoom> rooms = new HashMap<>();

    private final List<Reservation> reservations = new ArrayList<>();

    public static ReservationService getInstance() {
        return instance;
    }

    public void addRoom(IRoom room) {

        if (rooms.containsKey(room.getRoomNumber())) {
            throw new IllegalArgumentException("Room already exists.");
        }

        rooms.put(room.getRoomNumber(), room);
    }

    public IRoom getRoom(String roomId) {
        return rooms.get(roomId);
    }

    public Collection<IRoom> getAllRooms() {
        return rooms.values();
    }

    public Reservation reserveRoom(Customer customer,
                                   IRoom room,
                                   Date checkInDate,
                                   Date checkOutDate) {

        Reservation reservation =
                new Reservation(customer, room, checkInDate, checkOutDate);

        reservations.add(reservation);

        return reservation;
    }

    public Collection<IRoom> findRooms(Date checkInDate,
                                       Date checkOutDate) {

        List<IRoom> availableRooms = new ArrayList<>();

        for (IRoom room : rooms.values()) {

            boolean available = true;

            for (Reservation reservation : reservations) {

                if (reservation.getRoom().equals(room)) {

                    if (!(checkOutDate.before(reservation.getCheckInDate()) ||
                            checkInDate.after(reservation.getCheckOutDate()))) {

                        available = false;
                        break;
                    }
                }
            }

            if (available) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    public Collection<Reservation> getCustomersReservation(Customer customer) {

        List<Reservation> list = new ArrayList<>();

        for (Reservation r : reservations) {

            if (r.getCustomer().equals(customer)) {
                list.add(r);
            }
        }

        return list;
    }

    public Collection<Reservation> getAllReservations() {
        return reservations;
    }

    public void printAllReservation() {

        for (Reservation r : reservations) {
            System.out.println(r);
        }
    }
}