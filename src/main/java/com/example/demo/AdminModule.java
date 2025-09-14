package com.example.demo;

import java.util.Scanner;
import java.util.List;

public class AdminModule implements AutoCloseable {
    private final UserManager userManager;
    private final ReportManager reportManager;
    private Scanner scanner = new Scanner(System.in);

    public AdminModule() {
        this.userManager = new UserManager();
        this.reportManager = new ReportManager();
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void close() {
        scanner.close();
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Parking System Admin ===");
            System.out.println("1. Manage Parking Spots");
            System.out.println("2. Manage Users");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    manageParkingSpots();
                    break;
                }
                case 2 -> {
                    manageUsers();
                    break;
                }
                case 3 -> {
                    viewReports();
                    break;
                }
                case 0 -> {
                    System.out.println("Exiting admin system...");
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 0-3");
            }
        }
    }

    private void manageParkingSpots() {
        while (true) {
            System.out.println("\n=== Parking Spots Management ===");
            System.out.println("1. Add Parking Spot");
            System.out.println("2. Delete Parking Spot");
            System.out.println("3. View All Spots");
            System.out.println("4. Parked Cars Report");
            System.out.println("5. Shift Report With Payments");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String input = scanner.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    addParkingSpot();
                    break;
                }
                case 2 -> {
                    deleteParkingSpot();
                    break;
                }
                case 3 -> {
                    viewAllSpots();
                    break;
                }
                case 4 -> {
                    ParkedCarsReport();
                    break;
                }
                case 5 -> {
                    shiftReportWithPayments();
                    break;
                }
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 0-3");
            }
        }
    }

    private void shiftReportWithPayments() {
        ExitStationOperator.shiftReportPayments();
    }

    private void ParkedCarsReport() {
        EntryStationOperator.getParkedCars();
    }

    private void addParkingSpot() {
        int spotNumber = 0;
        do {
            System.out.print("Enter spots number that you want to add (positive number): ");
            spotNumber = scanner.nextInt();
        } while (spotNumber <= 0);
        try {
            ParkingSpotManager.addSpot(spotNumber);
            System.out.println("Success:the number of Spots from " + (ParkingSpotManager.getAllSpots() - spotNumber)
                    + " to " + (ParkingSpotManager.getAllSpots() - 1) + "' added successfully!");
        } catch (Exception e) {
            System.out.println("Error: Failed to add spot '" + spotNumber + "'");
            e.printStackTrace();
        }
    }

    private void deleteParkingSpot() {
        int totalSpots = ParkingSpotManager.getAllSpots();
        int spotNumber = 0;
        do {
            System.out.print("Enter number of spots to delete: ");
            spotNumber = scanner.nextInt();
        } while (spotNumber <= 0);
        try {
            ParkingSpotManager.deleteSpot(spotNumber);
            System.out.println("Success:the number of Spots from " + ParkingSpotManager.getAllSpots() + " to "
                    + (totalSpots - 1) + "' deleted successfully!");
        } catch (Exception e) {
            System.out.println("Error: Failed to delete spot '" + spotNumber + "'");
            e.printStackTrace();
        }
    }

    private void viewAllSpots() {
        EntryStationOperator.getAvailableSpots();
    }

    private void manageUsers() {
        while (true) {
            System.out.println("\n=== User Management ===");
            System.out.println("1. Add User");
            System.out.println("2. Delete User");
            System.out.println("3. View All Users");
            System.out.println("0. Back");
            System.out.print("Enter your choice: ");

            String input = scanner.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1 -> {
                    addUser();
                    break;
                }
                case 2 -> {
                    deleteUser();
                    break;
                }
                case 3 -> {
                    viewAllUsers();
                    break;
                }
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid choice! Please enter 0-3");
            }
        }
    }

    private void addUser() {
        System.out.print("Enter user ID: ");
        String userId = scanner.nextLine().trim();

        if (userManager.getUserById(userId) != null) {
            System.out.println("Error: User with ID '" + userId + "' already exists!");
            return;
        }

        System.out.print("Enter user name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter role (ADMIN/ATTENDANT): ");
        String role = scanner.nextLine().toUpperCase().trim();

        if (!role.equals("ADMIN") && !role.equals("ATTENDANT")) {
            System.out.println("Error: Invalid role! Must be ADMIN or ATTENDANT");
            return;
        }

        if (userManager.addUser(userId, name, role)) {
            System.out.println("Success: User '" + userId + "' added successfully!");
        } else {
            System.out.println("Error: Failed to add user '" + userId + "'");
        }
    }

    private void deleteUser() {
        System.out.print("Enter user ID to delete: ");
        String userId = scanner.nextLine().trim();

        if (userManager.getUserById(userId) == null) {
            System.out.println("Error: User '" + userId + "' not found!");
            return;
        }

        if (userManager.deleteUser(userId)) {
            System.out.println("Success: User '" + userId + "' deleted successfully!");
        } else {
            System.out.println("Error: Failed to delete user '" + userId + "'");
        }
    }

    private void viewAllUsers() {
        List<User> users = userManager.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No users available.");
        } else {
            System.out.println("\n=== All Users ===");
            System.out.printf("%-10s %-20s %-10s%n", "ID", "Name", "Role");
            System.out.println("--------------------------------");
            users.forEach(user -> System.out.printf("%-10s %-20s %-10s%n",
                    user.userId(),
                    user.name(),
                    user.role()));
            System.out.println("Total users: " + users.size());
        }
    }

    private void viewReports() {
        List<String> reports = reportManager.getAllReports();
        if (reports.isEmpty()) {
            System.out.println("No reports available.");
        } else {
            System.out.println("\n=== System Reports ===");
            reports.forEach(System.out::println);
            System.out.println("Total reports: " + reports.size());
        }
    }
}