package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.session.FtpSession;

import java.nio.file.Files;
import java.nio.file.Path;

public class MkdCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "MKD";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("Directory name required.")
                    .build();
        }

        Path dir;
        try {
            // 🔑 единая модель путей
            dir = PathResolver.resolve(session, argument);
        } catch (SecurityException e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Access denied.")
                    .build();
        }

        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Failed to create directory.")
                    .build();
        }

        return FtpResponse.builder()
                .code(257)
                .message("\"" + argument + "\" directory created.")
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(550)
                .message("Permission denied.")
                .build();
    }
}
