package com.example.demo;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UserManager {
    private final List<User> users;
    private static final String FILE_PATH = "data/users.txt";

    public UserManager() {
        this.users = new ArrayList<>();
        loadFromFile();
    }

    public boolean addUser(String userId, String name, String role) {
        if (getUserById(userId) != null) return false;

        users.add(new User(userId, name, role));
        saveToFile();
        return true;
    }

    public boolean deleteUser(String userId) {
        User user = getUserById(userId);
        if (user != null) {
            users.remove(user);
            saveToFile();
            return true;
        }
        return false;
    }

    public User getUserById(String userId) {
        for (User user : users) {
            if (user.userId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }

    private void saveToFile() {
        try {
            new File("data").mkdirs();
            try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
                for (User user : users) {
                    writer.println(user.userId() + "," + user.name() + "," + user.role());
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return;

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String[] data = scanner.nextLine().split(",");
                if (data.length == 3) {
                    users.add(new User(data[0], data[1], data[2]));
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Users file not found: " + e.getMessage());
        }
    }
}