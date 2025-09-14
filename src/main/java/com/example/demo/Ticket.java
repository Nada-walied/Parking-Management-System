package com.example.demo;

import java.time.Duration;
import java.time.LocalDateTime;

public class Ticket {
    public static int counter = TicketStorage.tickets.isEmpty() ? 1
            : TicketStorage.tickets.get(TicketStorage.tickets.size() - 1).entryID + 1;
    public int entryID;
    public int plateNumber;
    public LocalDateTime entryTime;
    public LocalDateTime exitTime;
    public int spotNumber;
    public long totalHours;

    public Ticket(int licensePlate) {
        this.entryID = Ticket.counter++;
        this.spotNumber = licensePlate;
        this.plateNumber = this.spotNumber;
        this.entryTime = LocalDateTime.now();
    }

    public void updateExitInfo() {
        this.exitTime = LocalDateTime.now();
        Duration duration = Duration.between(this.entryTime, this.exitTime);
        this.totalHours = duration.toSeconds();
    }

    public boolean hasExited() {
        return exitTime != null;
    }
}