package src.business;

import java.sql.SQLException;

import src.data.UserData;

public class Authenticate {
    private final UserData userData = new UserData();

    public User login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Username and password are required");
        }
        try {
            return userData.findByCredentials(username.trim(), password)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        } catch (SQLException e) {
            throw new RuntimeException("Could not reach the database: " + e);
        }
    }
}