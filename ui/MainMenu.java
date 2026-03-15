package ui;

import api.HotelResource;
import model.IRoom;
import model.Reservation;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainMenu {

    private static final HotelResource hotelResource = HotelResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void mainMenu() {

        while (true) {

            System.out.println("\nMain Menu");
            System.out.println("1. Find and reserve a room");
            System.out.println("2. See my reservations");
            System.out.println("3. Create an account");
            System.out.println("4. Admin");
            System.out.println("5. Exit");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {

                case 1:
                    findAndReserveRoom();
                    break;

                case 2:
                    seeReservations();
                    break;

                case 3:
                    createAccount();
                    break;

                case 4:
                    AdminMenu.adminMenu();
                    break;

                case 5:
                    System.out.println("Thank you for using the Hotel Reservation Application.");
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void createAccount() {

        try {

            System.out.println("Enter Email:");
            String email = scanner.nextLine();

            System.out.println("Enter First Name:");
            String firstName = scanner.nextLine();

            System.out.println("Enter Last Name:");
            String lastName = scanner.nextLine();

            hotelResource.createACustomer(email, firstName, lastName);

            System.out.println("Account created successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void seeReservations() {

        try {

            System.out.println("Enter your email:");
            String email = scanner.nextLine();

            Collection<Reservation> reservations =
                    hotelResource.getCustomersReservations(email);

            if (reservations == null || reservations.isEmpty()) {

                System.out.println("No reservations found.");

            } else {

                for (Reservation reservation : reservations) {
                    System.out.println(reservation);
                }
            }

        } catch (Exception e) {

            System.out.println("Customer not found. Please create an account first.");
        }
    }
    private static void findAndReserveRoom() {

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);

        Date checkIn;
        Date checkOut;

        try {

            System.out.println("Enter check-in date (dd/MM/yyyy):");
            String checkInInput = scanner.nextLine();

            if (!checkInInput.matches("\\d{2}/\\d{2}/\\d{4}")) {
                System.out.println("Invalid date format. Please use dd/MM/yyyy");
                return;
            }

            checkIn = sdf.parse(checkInInput);

            System.out.println("Enter check-out date (dd/MM/yyyy):");
            String checkOutInput = scanner.nextLine();

            if (!checkOutInput.matches("\\d{2}/\\d{2}/\\d{4}")) {
                System.out.println("Invalid date format. Please use dd/MM/yyyy");
                return;
            }

            checkOut = sdf.parse(checkOutInput);

        } catch (Exception e) {
            System.out.println("Invalid date format. Please use dd/MM/yyyy");
            return;
        }

        /* Allow booking starting today */
        Calendar calToday = Calendar.getInstance();
        calToday.set(Calendar.HOUR_OF_DAY, 0);
        calToday.set(Calendar.MINUTE, 0);
        calToday.set(Calendar.SECOND, 0);
        calToday.set(Calendar.MILLISECOND, 0);

        Date today = calToday.getTime();

        if (checkIn.before(today)) {
            System.out.println("Check-in date cannot be before today.");
            return;
        }

        if (checkOut.before(checkIn)) {
            System.out.println("Check-out date must be after check-in date.");
            return;
        }

        if (checkOut.equals(checkIn)) {
            System.out.println("Reservation must be at least one day long.");
            return;
        }

        Collection<IRoom> rooms = hotelResource.findARoom(checkIn, checkOut);

        /* If no rooms available */
        if (rooms.isEmpty()) {

            System.out.println("No rooms available for these dates.");

            Calendar cal = Calendar.getInstance();

            cal.setTime(checkIn);
            cal.add(Calendar.DATE, 7);
            Date newCheckIn = cal.getTime();

            cal.setTime(checkOut);
            cal.add(Calendar.DATE, 7);
            Date newCheckOut = cal.getTime();

            Collection<IRoom> recommendedRooms =
                    hotelResource.findARoom(newCheckIn, newCheckOut);

            if (recommendedRooms.isEmpty()) {
                System.out.println("No recommended rooms available.");
                return;
            }

            System.out.println("\nRecommended rooms available for these dates:");
            System.out.println("Check-in: " + sdf.format(newCheckIn));
            System.out.println("Check-out: " + sdf.format(newCheckOut));

            for (IRoom room : recommendedRooms) {
                System.out.println(room);
            }

            System.out.println("\nWould you like to book one of these rooms? (y/n)");
            String answer = scanner.nextLine();

            if (!answer.equalsIgnoreCase("y")) {
                return;
            }

            /* Use recommended dates */
            checkIn = newCheckIn;
            checkOut = newCheckOut;
            rooms = recommendedRooms;
        }

        System.out.println("\nAvailable Rooms:");

        for (IRoom room : rooms) {
            System.out.println(room);
        }

        System.out.println("\nWould you like to book a room? (y/n)");
        String answer = scanner.nextLine();

        if (!answer.equalsIgnoreCase("y")) {
            return;
        }

        System.out.println("Enter your email:");
        String email = scanner.nextLine();

        System.out.println("Enter room number:");
        String roomNumber = scanner.nextLine();

        IRoom room = hotelResource.getRoom(roomNumber);

        if (room == null) {
            System.out.println("Room not found.");
            return;
        }

        /* Prevent booking unavailable room */
        if (!rooms.contains(room)) {
            System.out.println("Selected room is not available for these dates.");
            return;
        }

        try {

            hotelResource.bookARoom(email, room, checkIn, checkOut);
            System.out.println("Reservation successful!");

        } catch (Exception e) {

            System.out.println("Customer account does not exist. Please create an account first.");
        }
    }
}