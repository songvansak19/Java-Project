package com.arena.model;

import java.util.regex.Pattern;

/** A registered account. Holds the password hash only, never the password. */
public class User {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,20}");
    private static final Pattern SHA256_HEX = Pattern.compile("[0-9a-f]{64}");

    private final String username;
    private final String passwordHash;

    public User(String username, String passwordHash) {
        if (!isValidUsername(username)) {
            throw new IllegalArgumentException("Invalid username");
        }
        if (passwordHash == null || !SHA256_HEX.matcher(passwordHash).matches()) {
            throw new IllegalArgumentException("Invalid password hash");
        }
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Letters, digits and underscore only, so a name can never break the CSV. */
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME.matcher(username).matches();
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String toCsvLine() {
        return username + "," + passwordHash;
    }

    public static User fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Bad user line: " + line);
        }
        return new User(parts[0].trim(), parts[1].trim());
    }
}