package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.session.FtpSession;

import java.nio.file.Files;
import java.nio.file.Path;

public class RmdCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "RMD";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("Directory name required.")
                    .build();
        }

        Path target;
        try {
            // 🔑 единая модель путей
            target = PathResolver.resolve(session, argument);
        } catch (SecurityException e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Access denied.")
                    .build();
        }

        if (!Files.exists(target) || !Files.isDirectory(target)) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Not a directory.")
                    .build();
        }

        // FTP RMD удаляет только пустые директории
        try (var stream = Files.list(target)) {
            if (stream.findAny().isPresent()) {
                return FtpResponse.builder()
                        .code(550)
                        .message("Directory not empty.")
                        .build();
            }
        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Failed to read directory.")
                    .build();
        }

        try {
            Files.delete(target);
        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Remove directory failed.")
                    .build();
        }

        return FtpResponse.builder()
                .code(250)
                .message("Directory deleted.")
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(530)
                .message("Please login first.")
                .build();
    }
}
