package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    // all valid users loaded from Users.txt
    private final List<User> users = new ArrayList<>();

    public UserService() {
        loadUsersFromFile();
    }

    private void loadUsersFromFile() {
        // Users.txt is in src/main/resources
        InputStream in = getClass().getResourceAsStream("/Users.txt");
        if (in == null) {
            System.err.println("Users.txt not found in resources!");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String text = line.trim();
                if (text.isEmpty()) continue;

                String[] parts = text.split("\\s+");
                if (parts.length < 2) {
                    // invalid line, ignore
                    continue;
                }

                String email = parts[0];
                String pass  = parts[1];

                try {
                    // this uses all your Lab1 validation logic
                    User u = new User(email, pass);
                    users.add(u);   // only valid users are stored
                } catch (IllegalArgumentException ex) {
                    // invalid user – just ignore for GUI
                    System.out.println(text + " -> " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading Users.txt: " + e.getMessage());
        }

        System.out.println("Loaded " + users.size() + " valid users from file.");
    }


    public boolean authenticate(String username, String password) {
        try {
            // validate format (throws if invalid)
            User tmp = new User(username, password);

            // check if this exact pair exists in the loaded list
            for (User u : users) {
                if (u.getName().equals(tmp.getName()) &&
                        u.getPassword().equals(tmp.getPassword())) {
                    return true;   // user exists in file
                }
            }

            // valid format but not found in file
            return false;

        } catch (IllegalArgumentException ex) {
            // invalid format (email or password rules failed)
            return false;
        }
    }
}
