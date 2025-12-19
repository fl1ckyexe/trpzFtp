package org.example.ftp.server.fs;

import org.example.ftp.server.session.FtpSession;

import java.nio.file.Path;

public final class PathResolver {

    private PathResolver() {}

    public static Path resolve(FtpSession session, String ftpPath) {

        Path base;

        // 1. null или пусто → текущий каталог
        if (ftpPath == null || ftpPath.isBlank()) {
            base = session.getCurrentDirectory();
        }
        // 2. абсолютный FTP-путь
        else if (ftpPath.startsWith("/")) {
            String relative = ftpPath.substring(1);
            base = session.getHomeDirectory().resolve(relative);
        }
        // 3. относительный FTP-путь
        else {
            base = session.getCurrentDirectory().resolve(ftpPath);
        }

        Path normalized = base.normalize().toAbsolutePath();

        // 4. Jail protection
        if (!normalized.startsWith(session.getHomeDirectory())) {
            throw new SecurityException("Access outside FTP root");
        }

        return normalized;
    }
}
