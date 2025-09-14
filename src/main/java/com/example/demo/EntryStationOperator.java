package com.example.demo;

public class EntryStationOperator {
    public static void insertTicket(int spotNumber) {
        TicketStorage.loadTickets();
        if (spotExists(spotNumber)) {
            System.out.println("Spot is already used. Ticket not inserted.");
            return;
        }

        TicketStorage.tickets.add(new Ticket(spotNumber));
        System.out.println("Ticket inserted successfully.");
        TicketStorage.saveTickets();
    }

    public static boolean spotExists(int spotNumber) {
        for (Ticket ticket : TicketStorage.tickets) {
            if (ticket.spotNumber == spotNumber && !ticket.hasExited()) {
                return true;
            }
        }
        return false;
    }

    public static void getAvailableSpots() {
        TicketStorage.loadTickets();
        for (int i = 0; i < ParkingSpotManager.getAllSpots(); i++) {
            boolean occupied = false;
            if (i % 10 == 0) {
                System.out.println("For platform " + (i / 10 + 1));
            }
            if (spotExists(i)) {
                System.out.println("The spot: " + i + " is occupied");
                occupied = true;
            }

            if (!occupied) {
                System.out.println("The spot: " + i + " is free");
            }
        }
    }

    public static void getParkedCars() {
        TicketStorage.loadTickets();
        for (int i = 0; i < ParkingSpotManager.getAllSpots(); i++) {
            boolean occupied = false;
            if (i % 10 == 0) {
                System.out.println("For platform " + (i / 10 + 1));
            }
            if (spotExists(i)) {
                occupied = true;
            }

            if (occupied) {
                for (Ticket ticket : TicketStorage.tickets) {
                    if (ticket.spotNumber == i && !ticket.hasExited()) {
                        System.out.println("The entry id is : " + ticket.entryID);
                        System.out.println("The spot number is : " + ticket.spotNumber);
                        System.out.println("The transaction date is : " + ticket.entryTime);
                    }
                }
            }
        }
    }
}