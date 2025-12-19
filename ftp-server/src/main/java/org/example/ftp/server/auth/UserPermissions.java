package org.example.ftp.server.auth;

import java.util.EnumSet;

public final class UserPermissions {

    private final EnumSet<Permission> set;

    private UserPermissions(EnumSet<Permission> set) {
        this.set = set;
    }

    public static UserPermissions full() {
        return new UserPermissions(EnumSet.allOf(Permission.class));
    }

    public static UserPermissions fromString(String s) {
        if (s == null || s.isBlank()) return full();
        String t = s.trim().toLowerCase();

        EnumSet<Permission> perms = EnumSet.noneOf(Permission.class);
        if (t.contains("r")) perms.add(Permission.READ);
        if (t.contains("w")) perms.add(Permission.WRITE);
        if (t.contains("e")) perms.add(Permission.EXECUTE);

        // если вдруг пусто — пусть хотя бы READ будет, чтобы не “убить” пользователя случайно
        if (perms.isEmpty()) perms.add(Permission.READ);

        return new UserPermissions(perms);
    }

    public boolean has(Permission p) {
        return set.contains(p);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (set.contains(Permission.READ)) sb.append('r');
        if (set.contains(Permission.WRITE)) sb.append('w');
        if (set.contains(Permission.EXECUTE)) sb.append('e');
        return sb.toString();
    }
}
