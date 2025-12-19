package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.session.FtpSession;

import java.nio.file.Files;
import java.nio.file.Path;

public class CwdCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "CWD";
    }


    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        try {

            if (argument == null || argument.isBlank()
                    || argument.equals("/") || argument.equals("\\")) {
                session.setCurrentDirectory(session.getHomeDirectory());

                return FtpResponse.builder()
                        .code(250)
                        .message("Directory successfully changed.")
                        .build();


            }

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

            if (!Files.isDirectory(target)) {
                return FtpResponse.builder()
                        .code(550)
                        .message("Not a directory.")
                        .build();
            }

            session.setCurrentDirectory(target);
            return FtpResponse.builder()
                    .code(250)
                    .message("Directory successfully changed.")
                    .build();

        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Failed to change directory.")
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
