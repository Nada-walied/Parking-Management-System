package com.example.demo;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TicketStorage {
    public static List<Ticket> tickets = new ArrayList<>();
    private static final String FILE_PATH = "tickets.txt";

    public static void loadTickets() {
        List<Ticket> ticketss = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                int entryID = Integer.parseInt(data[0]);
                int plateNumber = Integer.parseInt(data[1]);
                String entryTime = data[2];
                String exitTime = data[3];
                int spotNumber = Integer.parseInt(data[4]);
                long totalHours = Long.parseLong(data[5]);

                Ticket ticket = new Ticket(spotNumber);
                ticket.entryID = entryID;
                ticket.plateNumber = plateNumber;
                ticket.entryTime = LocalDateTime.parse(entryTime);
                ticket.exitTime = (exitTime.equals("null")) ? null : LocalDateTime.parse(exitTime);
                ticket.totalHours = totalHours;
                Ticket.counter = entryID + 1;
                ticketss.add(ticket);
            }
        } catch (IOException e) {
            System.out.println("Error loading tickets: " + e.getMessage());
        }
        TicketStorage.tickets = ticketss;
    }

    public static void saveTickets() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Ticket ticket : tickets) {
                writer.write(ticket.entryID + "," +
                        ticket.plateNumber + "," +
                        ticket.entryTime + "," +
                        (ticket.exitTime == null ? "null" : ticket.exitTime) + "," +
                        ticket.spotNumber + "," +
                        ticket.totalHours);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving tickets: " + e.getMessage());
        }
    }
}