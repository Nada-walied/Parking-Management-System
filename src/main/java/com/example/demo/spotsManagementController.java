package com.example.demo;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class spotsManagementController {
    @FXML
    private TextField parkingSpotField;
    @FXML
    private Button addSpotButton;
    @FXML
    private Button deleteSpotButton;
    @FXML
    private Button viewAllSpotsButton;
    @FXML
    private Button parkedCarsReportButton;
    @FXML
    private Button shiftReportButton;
    @FXML
    private ListView<String> parkingSpotListView;
    @FXML
    private Label messageLabel;

    public Stage stage;
    private Scene scene;

    private ObservableList<String> parkingSpots = FXCollections.observableArrayList();
    private static final String FILE_NAME = "parking_spots.txt";

    @FXML
    private void initialize() {
        // Load parking spots from file
        try {
            List<String> loadedSpots = Files.readAllLines(Paths.get(FILE_NAME));
            parkingSpots.addAll(loadedSpots);
            System.out.println("✅ Parking spots loaded from file.");
            sortSpotsNumerically(); // Ensure spots are sorted when loaded
        } catch (IOException e) {
            System.out.println("❌ Error loading parking spots from file.");
        }

        // Initialize the parking spot list
        parkingSpotListView.setItems(parkingSpots);
    }

    @FXML
    private void addParkingSpot() {
        String input = parkingSpotField.getText().trim();

        if (input.isEmpty() || !input.matches("\\d+")) {
            messageLabel.setText("⚠️ Please enter a valid number of spots.");
            return;
        }

        int numSpots = Integer.parseInt(input);
        List<Integer> availableNumbers = findAvailableSpotNumbers(numSpots);

        for (int spotNumber : availableNumbers) {
            String spot = "Spot " + spotNumber;
            parkingSpots.add(spot);
        }

        sortSpotsNumerically();
        saveSpotsToFile();
        messageLabel.setText("✅ " + numSpots + " parking spots added successfully!");
        parkingSpotField.clear();
    }

    private List<Integer> findAvailableSpotNumbers(int numSpotsNeeded) {
        List<Integer> existingNumbers = parkingSpots.stream()
                .map(spot -> Integer.parseInt(spot.replace("Spot ", "")))
                .sorted()
                .collect(Collectors.toList());

        List<Integer> availableNumbers = new ArrayList<>();
        int currentNumber = 1;

        // First fill any gaps in the existing numbers
        for (int existingNum : existingNumbers) {
            while (currentNumber < existingNum && availableNumbers.size() < numSpotsNeeded) {
                availableNumbers.add(currentNumber);
                currentNumber++;
            }
            currentNumber = existingNum + 1;
        }

        // If we still need more spots, add new consecutive numbers at the end
        while (availableNumbers.size() < numSpotsNeeded) {
            availableNumbers.add(currentNumber);
            currentNumber++;
        }

        return availableNumbers.subList(0, numSpotsNeeded);
    }

    private void sortSpotsNumerically() {
        parkingSpots.sort((s1, s2) -> {
            int n1 = Integer.parseInt(s1.replace("Spot ", ""));
            int n2 = Integer.parseInt(s2.replace("Spot ", ""));
            return Integer.compare(n1, n2);
        });
    }

    @FXML
    private void deleteParkingSpot() {
        String selectedSpot = parkingSpotListView.getSelectionModel().getSelectedItem();

        if (selectedSpot == null) {
            messageLabel.setText("⚠️ Please select a spot to delete.");
            return;
        }

        parkingSpots.remove(selectedSpot);
        saveSpotsToFile();
        messageLabel.setText("❌ Spot deleted: " + selectedSpot);
    }

    @FXML
    private void viewAllSpots() {
        messageLabel.setText("🅿️ Total Spots: " + parkingSpots.size());
    }

    @FXML
    private void parkedCarsReport() {
        messageLabel.setText("🚗 Parked Cars Report: " + parkingSpots.size() + " empty spots.");
    }

    @FXML
    private void shiftReportWithPayments() {
        messageLabel.setText("💰 Shift Report with Payments: " + parkingSpots.size() * 10 + " $ collected.");
    }

    private void saveSpotsToFile() {
        try {
            Files.write(Paths.get(FILE_NAME), parkingSpots);
            System.out.println("✅ Parking spots saved to file.");
        } catch (IOException e) {
            System.out.println("❌ Error saving parking spots to file.");
        }
    }

    public void scene1(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("admin.fxml"));
        stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}