package com.arena.service;

import com.arena.model.User;
import com.arena.storage.FileManager;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;

/** Registration, login, password hashing and the 3-attempt lockout. */
public class AuthService {
    public static final int MAX_ATTEMPTS = 3;
    private static final int MIN_PASSWORD_LENGTH = 6;

    public enum Result {
        SUCCESS, INVALID_USERNAME, WEAK_PASSWORD, USERNAME_TAKEN, WRONG_CREDENTIALS, LOCKED
    }

    private final FileManager fileManager;
    // Keys are lower-case usernames, so "Hero" and "hero" are the same account.
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Integer> failedAttempts = new HashMap<>();

    public AuthService(FileManager fileManager) {
        this.fileManager = fileManager;
        try {
            for (User user : fileManager.loadUsers()) {
                users.put(key(user.getUsername()), user);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load users", e);
        }
    }

    public Result register(String username, String password) {
        if (!User.isValidUsername(username)) {
            return Result.INVALID_USERNAME;
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return Result.WEAK_PASSWORD;
        }
        String key = key(username);
        if (users.containsKey(key)) {
            return Result.USERNAME_TAKEN;
        }
        users.put(key, new User(username, hashPassword(username, password)));
        try {
            fileManager.saveUsers(users.values());
        } catch (IOException e) {
            users.remove(key); // keep memory and file in step
            throw new UncheckedIOException("Could not save users", e);
        }
        return Result.SUCCESS;
    }

    public Result login(String username, String password) {
        if (username == null || password == null || username.isBlank()) {
            return Result.WRONG_CREDENTIALS;
        }
        String key = key(username);
        if (getRemainingAttempts(username) == 0) {
            return Result.LOCKED;
        }
        User user = users.get(key);
        if (user != null && user.getPasswordHash().equals(hashPassword(username, password))) {
            failedAttempts.remove(key);
            return Result.SUCCESS;
        }
        failedAttempts.merge(key, 1, Integer::sum);
        return getRemainingAttempts(username) == 0 ? Result.LOCKED : Result.WRONG_CREDENTIALS;
    }

    public int getRemainingAttempts(String username) {
        return Math.max(0, MAX_ATTEMPTS - failedAttempts.getOrDefault(key(username), 0));
    }

    /** The account with this name, or null. Call after a successful login. */
    public User getUser(String username) {
        return users.get(key(username));
    }

    /**
     * SHA-256 as hex. The username is mixed in so equal passwords give different
     * hashes.
     */
    public static String hashPassword(String username, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(
                    (key(username) + ":" + password).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes); // write those byte to 64 character
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static String key(String username) {
        return username.toLowerCase(Locale.ROOT);
    }
}
