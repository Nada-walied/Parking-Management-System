package com.example.demo;

public class ExitStationOperator {
    public static Ticket findTicket(int entryID) {
        for (Ticket ticket : TicketStorage.tickets) {
            if (ticket.entryID == entryID) {
                return ticket;
            }
        }
        return null;
    }

    public static long updateExitTimeAndReturnHours(int entryID) {
        Ticket ticket = findTicket(entryID);
        ticket.updateExitInfo();
        System.out.println("Ticket updated successfully.");
        ticket.spotNumber = -1;
        TicketStorage.saveTickets();
        return ticket.totalHours;
    }

    public static void shiftReportPayments() {
        TicketStorage.loadTickets();
        System.out.println("The ticket is exist is : ");
        int totalAmount = 0;
        for (Ticket ticket : TicketStorage.tickets) {
            if (ticket.spotNumber == -1) {
                System.out.println("ticket id : " + ticket.entryID);
                System.out.println("spot number : " + ticket.plateNumber);
                System.out.println("entry time : " + ticket.entryTime);
                System.out.println("exit time : " + ticket.exitTime);
                System.out.println("total hours : " + ticket.totalHours);
                System.out.println("Amount due: $" + (ticket.totalHours * 3));
                totalAmount += (ticket.totalHours * 3);
            }
        }
        System.out.println("Total amount due: $" + totalAmount);
    }
}