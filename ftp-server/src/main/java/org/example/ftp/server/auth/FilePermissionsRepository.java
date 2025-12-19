package org.example.ftp.server.auth;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class FilePermissionsRepository implements PermissionsRepository {

    private final Path file;

    public FilePermissionsRepository(Path file) {
        this.file = file;
    }

    @Override
    public UserPermissions getForUser(String username) {
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            }
        } catch (Exception ignored) {}

        String raw = p.getProperty(username);
        // если нет записи — по умолчанию полный доступ (самое безопасное поведение)
        return raw == null ? UserPermissions.full() : UserPermissions.fromString(raw);
    }
}
