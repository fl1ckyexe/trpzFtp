package org.example.ftp.server.auth;

import org.example.ftp.server.session.FtpSession;

import java.util.EnumSet;

public class PermissionService {


    public EnumSet<Permission> permissionsFor(FtpSession session) {
        if ("admin".equalsIgnoreCase(session.getUsername())) {
            return EnumSet.of(Permission.R, Permission.W, Permission.E);
        }
        return EnumSet.of(Permission.R, Permission.E);
    }

    public boolean canRead(FtpSession s) { return permissionsFor(s).contains(Permission.R); }
    public boolean canWrite(FtpSession s) { return permissionsFor(s).contains(Permission.W); }
    public boolean canEnter(FtpSession s) { return permissionsFor(s).contains(Permission.E); }
}
