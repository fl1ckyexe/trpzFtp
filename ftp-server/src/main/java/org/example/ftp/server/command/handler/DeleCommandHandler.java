package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.session.FtpSession;

import java.nio.file.Files;
import java.nio.file.Path;

public class DeleCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "DELE";
    }


    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("File name required.")
                    .build();


        }

        try {
            String normalized = argument.replace('\\', '/');
            Path target;

            try {
                target = PathResolver.resolve(session, argument);
            } catch (SecurityException e) {
                return FtpResponse.builder()
                        .code(550)
                        .message("Access denied.")
                        .build();
            }


            if (!target.startsWith(session.getHomeDirectory())) {
                return FtpResponse.builder()
                        .code(550)
                        .message("Access denied.")
                        .build();


            }

            if (!Files.exists(target) || !Files.isRegularFile(target)) {
                return FtpResponse.builder()
                        .code(550)
                        .message("File not found.")
                        .build();

            }

            Files.delete(target);
            return FtpResponse.builder()
                    .code(250)
                    .message("File deleted.")
                    .build();


        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Delete failed.")
                    .build();


        }
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(530)
                .message("Please login first.")
                .build();

    }
}
