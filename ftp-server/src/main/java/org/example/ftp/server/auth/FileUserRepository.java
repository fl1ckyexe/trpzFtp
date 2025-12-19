package org.example.ftp.server.auth;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

public class FileUserRepository implements UserRepository {

    private final Path file;

    public FileUserRepository(Path file) {
        this.file = file;
    }

    @Override
    public synchronized Optional<User> findByUsername(String username) {
        Properties p = load();
        String hash = p.getProperty(username);
        if (hash == null) return Optional.empty();
        return Optional.of(new User(username, hash));
    }

    @Override
    public synchronized void createUser(String username, String passwordHash) {
        Properties p = load();
        if (p.containsKey(username)) {
            throw new IllegalStateException("User already exists: " + username);
        }
        p.setProperty(username, passwordHash);
        store(p);
    }

    private Properties load() {
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            } else {
                if (file.getParent() != null) Files.createDirectories(file.getParent());
                Files.createFile(file);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load users file", e);
        }
        return p;
    }

    private void store(Properties p) {
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "FTP users");
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store users file", e);
        }
    }
}
