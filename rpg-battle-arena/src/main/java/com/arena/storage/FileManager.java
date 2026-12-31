package com.arena.storage;

import com.arena.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** CSV storage. Users only for now; heroes and items come later. */
public class FileManager {
    private final Path usersFile;

    public FileManager() {
        // Works when started from JavaProject/ or from rpg-battle-arena/
        this(Files.isDirectory(Path.of("rpg-battle-arena"))
                ? Path.of("rpg-battle-arena", "data")
                : Path.of("data"));
    }

    public FileManager(Path dataDir) {
        this.usersFile = dataDir.resolve("users.csv");
    }

    public List<User> loadUsers() throws IOException {
        List<User> users = new ArrayList<>();
        if (!Files.exists(usersFile)) {
            return users;
        }
        try (BufferedReader reader = Files.newBufferedReader(usersFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    users.add(User.fromCsvLine(line));
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipped a bad line in users.csv");
                }
            }
        }
        return users;
    }

    public void saveUsers(Collection<User> users) throws IOException {
        Files.createDirectories(usersFile.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(usersFile, StandardCharsets.UTF_8)) {
            for (User user : users) {
                writer.write(user.toCsvLine());
                writer.newLine();
            }
        }
    }
}