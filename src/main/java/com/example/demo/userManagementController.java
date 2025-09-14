package com.example.demo;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class userManagementController {
    public Stage stage;
    private Scene scene;

    @FXML
    private TextField userIdField;
    @FXML
    private TextField usernameField;
    @FXML
    private ComboBox<String> roleComboBox;
    @FXML
    private Button addUserButton;
    @FXML
    private Button deleteUserButton;
    @FXML
    private ListView<String> userListView;
    @FXML
    private Label messageLabel;

    private ObservableList<String> users = FXCollections.observableArrayList();
    private static final String FILE_NAME = "users.txt";

    // Change scene to admin.fxml
    public void scene3(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("admin.fxml"));
        stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void initialize() {
        // Initialize the user list
        userListView.setItems(users);

        // Load users from file
        try {
            List<String> loadedUsers = Files.readAllLines(Paths.get(FILE_NAME));
            users.addAll(loadedUsers);
            System.out.println("✅ Users loaded from file.");
        } catch (IOException e) {
            System.out.println("❌ Error loading users from file.");
        }

        // Initialize role options
        roleComboBox.setItems(FXCollections.observableArrayList("Admin", "Attendant"));
    }

    @FXML
    private void addUser() {
        String userId = userIdField.getText().trim();
        String username = usernameField.getText().trim();
        String role = roleComboBox.getValue();

        if (userId.isEmpty() || username.isEmpty() || role == null) {
            messageLabel.setText("⚠ Please enter ID, Name, and select a Role.");
            return;
        }

        // Add the user
        String userInfo = "ID: " + userId + " | Name: " + username + " | Role: " + role;
        users.add(userInfo);
        messageLabel.setText("✅ User added successfully: " + userInfo);

        // Save to file
        try {
            Files.write(Paths.get(FILE_NAME), users);
            System.out.println("✅ User saved to file.");
        } catch (IOException e) {
            System.out.println("❌ Error saving user to file.");
        }

        // Clear input fields
        userIdField.clear();
        usernameField.clear();
        roleComboBox.getSelectionModel().clearSelection();
    }

    @FXML
    private void deleteUser() {
        String selectedUser = userListView.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {
            messageLabel.setText("⚠ Please select a user to delete.");
            return;
        }

        // Remove the user
        users.remove(selectedUser);
        messageLabel.setText("❌ User deleted: " + selectedUser);

        // Save to file
        try {
            Files.write(Paths.get(FILE_NAME), users);
            System.out.println("✅ User list updated in file.");
        } catch (IOException e) {
            System.out.println("❌ Error updating user list in file.");
        }
    }

}