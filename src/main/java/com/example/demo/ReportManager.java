package com.example.demo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ReportManager {
    private final List<String> reports;
    private static final String FILE_PATH = "data/reports.txt";

    public ReportManager() {
        this.reports = new ArrayList<>();
        loadFromFile();
    }

    public void addReport(String report) {
        reports.add(report);
        saveToFile();
    }

    public List<String> getAllReports() {
        return new ArrayList<>(reports);
    }

    private void saveToFile() {
        try {
            new File("data").mkdirs();
            try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
                for (String report : reports) {
                    writer.println(report);
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving reports: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                reports.add(scanner.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.err.println("Reports file not found: " + e.getMessage());
        }
    }
}