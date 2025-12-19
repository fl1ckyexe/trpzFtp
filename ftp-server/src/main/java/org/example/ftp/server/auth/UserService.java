package org.example.ftp.server.auth;

public class UserService {

    private final UserRepository repo;
    private final PasswordHasher hasher;
    private final PermissionsRepository permissionsRepo;

    public UserService(UserRepository repo, PasswordHasher hasher, PermissionsRepository permissionsRepo) {
        this.repo = repo;
        this.hasher = hasher;
        this.permissionsRepo = permissionsRepo;
    }

    public UserPermissions permissionsOf(String username) {
        return permissionsRepo.getForUser(username);
    }


    public boolean authenticate(String username, String rawPassword) {
        return repo.findByUsername(username)
                .map(u -> hasher.verify(rawPassword, u.getPasswordHash()))
                .orElse(false);
    }

    public void createUser(String username, String rawPassword) {
        repo.createUser(username, hasher.hash(rawPassword));
    }
}
