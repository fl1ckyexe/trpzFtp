package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.session.FtpSession;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class StorCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "STOR";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("Missing file name.")
                    .build();
        }

        Path target;
        try {
            target = PathResolver.resolve(session, argument);
        } catch (SecurityException e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Access denied.")
                    .build();
        }

        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }

            try (
                    Socket dataConnection = session.getPassiveDataSocket().accept();
                    InputStream in = dataConnection.getInputStream();
                    OutputStream out = Files.newOutputStream(
                            target,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING
                    )
            ) {
                in.transferTo(out);
            }

        } catch (IOException e) {
            return FtpResponse.builder()
                    .code(426)
                    .message("Connection closed; transfer aborted.")
                    .build();
        } finally {
            try {
                session.closePassiveDataSocket();
            } catch (IOException ignored) {}
        }

        return FtpResponse.builder()
                .code(226)
                .message("Transfer complete.")
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(425)
                .message("Use PASV first.")
                .build();
    }
}
