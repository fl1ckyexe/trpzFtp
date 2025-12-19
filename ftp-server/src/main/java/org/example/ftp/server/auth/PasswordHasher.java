package org.example.ftp.server.auth;

public interface PasswordHasher {
    String hash(String rawPassword);
    boolean verify(String rawPassword, String hash);
}
