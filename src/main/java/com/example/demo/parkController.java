package com.example.demo;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class parkController {

    // UI Elements
    @FXML
    private TextField entryIdField;
    @FXML
    private TextField plateNumberField;
    @FXML
    private TextField ticketIdField;
    @FXML
    private Label resultLabel;
    @FXML
    private Button printTicketButton;
    @FXML
    private Button payForParkingButton;
    @FXML
    private Button monitorSpotsButton;
    @FXML
    private Button adviseFreeSpotButton;
    @FXML
    private Button calculateHoursButton;
    private Scene scene;
    private Stage stage;

    // Store entry information (Entry ID -> Entry Time)
    private Map<String, String> tickets = new HashMap<>();
    // Store plate numbers (Plate Number -> Entry ID)
    private Map<String, String> plateNumbers = new HashMap<>();
    private static final String TICKETS_FILE = "tickets.txt";

    // Total parking spots
    private int totalSpots = 50;
    private int occupiedSpots = 0;
    private static final String SPOTS_FILE = "spots.txt";

    @FXML
    public void initialize() {
        loadParkingData();
    }

    private void loadParkingData() {
        try {
            // Load tickets and plate numbers
            if (Files.exists(Paths.get(TICKETS_FILE))) {
                List<String> lines = Files.readAllLines(Paths.get(TICKETS_FILE));
                for (String line : lines) {
                    String[] parts = line.split(",");
                    if (parts.length == 3) { // entryId,plateNumber,entryTime
                        tickets.put(parts[0], parts[2]);
                        plateNumbers.put(parts[1], parts[0]);
                    }
                }
                occupiedSpots = tickets.size();
                System.out.println("✅ Tickets loaded from file.");
            } else {
                System.out.println("ℹ Tickets file not found. Starting with empty tickets.");
            }

            // Load spots
            if (Files.exists(Paths.get(SPOTS_FILE))) {
                List<String> spotsData = Files.readAllLines(Paths.get(SPOTS_FILE));
                if (!spotsData.isEmpty()) {
                    String[] parts = spotsData.get(0).split(",");
                    if (parts.length == 2) {
                        try {
                            totalSpots = Integer.parseInt(parts[0]);
                            occupiedSpots = Integer.parseInt(parts[1]);
                        } catch (NumberFormatException e) {
                            System.err.println("❌ Error parsing spots data from file.");
                        }
                    }
                }
                System.out.println("✅ Spots data loaded from file.");
            } else {
                saveParkingData(); // Save initial spots data if file doesn't exist
                System.out.println("ℹ Spots file not found. Saving initial spots data.");
            }
        } catch (IOException e) {
            System.err.println("❌ Error loading parking data from files.");
        }
    }

    private void saveParkingData() {
        try (PrintWriter ticketsWriter = new PrintWriter(new FileWriter(TICKETS_FILE));
             PrintWriter spotsWriter = new PrintWriter(new FileWriter(SPOTS_FILE))) {

            // Save tickets with plate numbers
            for (Map.Entry<String, String> entry : tickets.entrySet()) {
                // Find the plate number for this entry ID
                String plateNumber = plateNumbers.entrySet().stream()
                        .filter(e -> e.getValue().equals(entry.getKey()))
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .orElse("");
                ticketsWriter.println(entry.getKey() + "," + plateNumber + "," + entry.getValue());
            }
            System.out.println("✅ Tickets data saved to file.");

            // Save spots
            spotsWriter.println(totalSpots + "," + occupiedSpots);
            System.out.println("✅ Spots data saved to file.");

        } catch (IOException e) {
            System.err.println("❌ Error saving parking data to files.");
            resultLabel.setText("❌ Error saving parking data!");
        }
    }

    /**
     * Prints a ticket for the customer at the entry station.
     * Requires: Entry ID, Plate Number, Transaction Date
     */
    @FXML
    private void printTicket() {
        String entryId = entryIdField.getText().trim();
        String plateNumber = plateNumberField.getText().trim().toUpperCase(); // Normalize plate number
        LocalDateTime transactionDate = LocalDateTime.now();

        // Validate input fields
        if (entryId.isEmpty() || plateNumber.isEmpty()) {
            resultLabel.setText("⚠ Please enter both Entry ID and Plate Number!");
            return;
        }

        // Ensure Entry ID is numeric only
        if (!entryId.matches("\\d+")) {
            resultLabel.setText("⚠ Entry ID should contain numbers only!");
            return;
        }

        // Check for duplicate Entry ID (regardless of plate number)
        if (tickets.containsKey(entryId)) {
            resultLabel.setText("❌ This Entry ID is already in use!");
            return;
        }

        // Check for duplicate Plate Number (regardless of entry ID)
        if (plateNumbers.containsKey(plateNumber)) {
            resultLabel.setText("❌ This Plate Number is already parked!");
            return;
        }

        // Check if the parking is full
        if (occupiedSpots >= totalSpots) {
            resultLabel.setText("🚫 No free spots available. Parking is full!");
            return;
        }

        // Store entry information
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedDate = transactionDate.format(formatter);
        tickets.put(entryId, formattedDate);
        plateNumbers.put(plateNumber, entryId);
        occupiedSpots++;
        saveParkingData(); // Save immediately

        // Display the ticket information
        resultLabel.setText(
                "✅ Ticket Printed:\n" +
                        "🔑 Entry ID: " + entryId + "\n" +
                        "🚗 Plate Number: " + plateNumber + "\n" +
                        "📅 Transaction Date: " + formattedDate + "\n" +
                        "🅿 Free Spots Remaining: " + (totalSpots - occupiedSpots)
        );

        // Clear input fields after printing
        entryIdField.clear();
        plateNumberField.clear();
    }

    @FXML
    private void payForParking() {
        String entryId = entryIdField.getText().trim();

        // Validate Entry ID
        if (entryId.isEmpty()) {
            resultLabel.setText("⚠ Please enter the Entry ID to pay!");
            return;
        }

        // Ensure Entry ID is numeric only
        if (!entryId.matches("\\d+")) {
            resultLabel.setText("⚠ Entry ID should contain numbers only!");
            return;
        }

        // Check if the Entry ID exists
        if (!tickets.containsKey(entryId)) {
            resultLabel.setText("❌ Entry ID not found! Please check the number.");
            return;
        }

        // Retrieve the stored transaction date
        String entryTimeString = tickets.get(entryId);
        LocalDateTime entryTime = LocalDateTime.parse(entryTimeString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime exitTime = LocalDateTime.now();

        // Calculate the parking duration and cost
        Duration duration = Duration.between(entryTime, exitTime);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        long cost = hours * 10;
        if (minutes > 0) {
            cost += 10; // Charge for an extra hour if there are remaining minutes
        }

        // Display the payment details
        resultLabel.setText(
                "💰 Payment Successful:\n" +
                        "🔑 Entry ID: " + entryId + "\n" +
                        "🕒 Parking Duration: " + hours + " hours and " + minutes + " minutes\n" +
                        "💵 Amount Due: " + cost + " units"
        );

        // Remove the entry record after payment
        tickets.remove(entryId);
        // Remove the plate number associated with this entry
        plateNumbers.values().removeIf(value -> value.equals(entryId));
        occupiedSpots--;
        saveParkingData(); // Save immediately
        entryIdField.clear();
    }

    /**
     * Shows available spots
     */
    @FXML
    private void monitorFreeSpots() {
        int freeSpots = totalSpots - occupiedSpots;
        resultLabel.setText("🅿 Free Spots: " + freeSpots + " / " + totalSpots);
    }

    /**
     * Advises customer with the next free spot
     */
    @FXML
    private void adviseFreeSpot() {
        if (occupiedSpots < totalSpots) {
            resultLabel.setText("✅ Free Spot Available! Please proceed.");
        } else {
            resultLabel.setText("🚫 No free spots available.");
        }
    }

    public void scene2(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("hello-view.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}