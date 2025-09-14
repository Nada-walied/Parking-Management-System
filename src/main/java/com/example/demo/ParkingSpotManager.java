package com.example.demo;

import java.io.*;
import java.util.Scanner;

public class ParkingSpotManager {
    public static int totalSpots = 0;

    public static boolean addSpot(int addedSpots) {
        loadTotalSpots();
        ParkingSpotManager.totalSpots += addedSpots;
        saveTotalSpots();
        return true;
    }

    public static boolean deleteSpot(int deletedSpot) {
        loadTotalSpots();
        if (deletedSpot > ParkingSpotManager.totalSpots) {
            ParkingSpotManager.totalSpots = 0;
        } else
            ParkingSpotManager.totalSpots -= deletedSpot;
        saveTotalSpots();
        return true;
    }

    public static int getAllSpots() {
        loadTotalSpots();
        return ParkingSpotManager.totalSpots;
    }

    public static void saveTotalSpots() {
        try (FileWriter writer = new FileWriter("totalSpots.txt")) {
            writer.write(String.valueOf(ParkingSpotManager.totalSpots));
        } catch (IOException e) {
            System.out.println("Error saving to file: " + e.getMessage());
        }
    }

    public static void loadTotalSpots() {
        try (FileReader reader = new FileReader("totalSpots.txt");
             Scanner scanner = new Scanner(reader)) {
            if (scanner.hasNextInt()) {
                ParkingSpotManager.totalSpots = scanner.nextInt();
            } else {
                System.out.println("File is empty or does not contain a valid integer.");
            }
        } catch (IOException e) {
            System.out.println("Error loading from file: " + e.getMessage());
        }
    }
}