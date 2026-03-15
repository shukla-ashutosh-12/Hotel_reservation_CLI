package ui;

import api.AdminResource;
import model.*;

import java.util.Collection;
import java.util.Scanner;

public class AdminMenu {

    private static final AdminResource adminResource = AdminResource.getInstance();
    private static final Scanner scanner = new Scanner(System.in);

    public static void adminMenu() {

        while (true) {

            System.out.println("\nAdmin Menu");
            System.out.println("1. See all customers");
            System.out.println("2. See all rooms");
            System.out.println("3. See all reservations");
            System.out.println("4. Add a room");
            System.out.println("5. Back to main menu");

            int choice;

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }

            switch (choice) {

                case 1:

                    Collection<Customer> customers = adminResource.getAllCustomers();

                    if (customers.isEmpty()) {
                        System.out.println("No customers found.");
                    } else {
                        customers.forEach(System.out::println);
                    }

                    break;

                case 2:

                    Collection<IRoom> rooms = adminResource.getAllRooms();

                    if (rooms.isEmpty()) {
                        System.out.println("No rooms found.");
                    } else {
                        rooms.forEach(System.out::println);
                    }

                    break;

                case 3:

                    Collection<Reservation> reservations = adminResource.getAllReservations();

                    if (reservations.isEmpty()) {
                        System.out.println("No reservations found.");
                    } else {
                        reservations.forEach(System.out::println);
                    }

                    break;

                case 4:

                    addRoom();
                    break;

                case 5:
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private static void addRoom() {

        try {

            System.out.println("Enter room number:");
            String roomNumber = scanner.nextLine();

            System.out.println("Enter price:");
            double price = Double.parseDouble(scanner.nextLine());

            System.out.println("Enter room type (1 for SINGLE, 2 for DOUBLE):");

            String typeInput = scanner.nextLine();

            if (typeInput.isEmpty()) {
                System.out.println("Room type cannot be empty.");
                return;
            }

            int type = Integer.parseInt(typeInput);

            RoomType roomType;

            if (type == 1) {
                roomType = RoomType.SINGLE;
            } else if (type == 2) {
                roomType = RoomType.DOUBLE;
            } else {
                System.out.println("Invalid room type. Please enter 1 or 2.");
                return;
            }

            IRoom room;

            if (price == 0) {
                room = new FreeRoom(roomNumber, roomType);
            } else {
                room = new Room(roomNumber, price, roomType);
            }

            adminResource.addRoom(room);

            System.out.println("Room added successfully.");

        } catch (NumberFormatException e) {

            System.out.println("Invalid number entered.");

        } catch (Exception e) {

            System.out.println("Error adding room: " + e.getMessage());
        }
    }
}