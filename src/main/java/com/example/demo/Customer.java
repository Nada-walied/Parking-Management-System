package com.example.demo;

import java.time.LocalDateTime;
import java.util.Scanner;

public class Customer {
    static Scanner scanner = new Scanner(System.in);

    public static void parkingTicket() {
        EntryStationOperator.getAvailableSpots();
        System.out.print("Enter spot number that you want :");
        int spot = scanner.nextInt();
        while (ParkingSpotManager.getAllSpots() <= spot || spot < 0 || EntryStationOperator.spotExists(spot)) {
            System.out.println("Invalid!Enter spot number");
            spot = scanner.nextInt();
        }
        EntryStationOperator.insertTicket(spot);

        System.out.println("The entry id is : " + (Ticket.counter - 1));
        System.out.println("The spot number is : " + spot);
        System.out.println("The transaction date is : " + LocalDateTime.now());

        TicketStorage.saveTickets();
    }

    public static void exit(int entryID) {
        long totalHours = ExitStationOperator.updateExitTimeAndReturnHours(entryID);
        System.out.println("Parking duration: " + totalHours);
        System.out.println("Amount due: $" + (totalHours * 3));
        System.out.println("Payment completed. Thank you!");
    }
}