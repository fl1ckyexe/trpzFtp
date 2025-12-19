package org.example.ftp.server;

import java.nio.file.Path;

public class FtpServerMain {

    public static void main(String[] args) {
        Path ftpRoot = Path.of("ftp-root").toAbsolutePath().normalize();

        FtpServer server = new FtpServer(2121);
        server.start();
    }
}
