package services;

import models.User;
import java.io.*;
import java.util.*;

/**
 * Handles user registration, login, and persistent storage.
 */
public class AuthService {
    private final Map<String, User> users = new HashMap<>();
    private static final String DATA_FILE = "data/users.dat";
    private static final double STARTING_BALANCE = 100_000.0;

    public AuthService() { loadUsers(); }

    public boolean register(String username, String password) {
        if (username.isBlank() || password.isBlank()) return false;
        if (users.containsKey(username.toLowerCase())) return false;
        users.put(username.toLowerCase(), new User(username, password, STARTING_BALANCE));
        saveUsers();
        return true;
    }

    public Optional<User> login(String username, String password) {
        User u = users.get(username.toLowerCase());
        if (u != null && u.checkPassword(password)) return Optional.of(u);
        return Optional.empty();
    }

    public void saveUsers() {
        new File("data").mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("  [Warning] Could not save user data.");
        }
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            users.putAll((Map<String, User>) ois.readObject());
        } catch (Exception ignored) {}
    }
}
