package org.example.ftp.server.auth;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    void createUser(String username, String passwordHash);
}
