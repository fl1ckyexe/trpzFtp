package org.example.ftp.server.auth;

public interface PermissionsRepository {
    UserPermissions getForUser(String username);
}
