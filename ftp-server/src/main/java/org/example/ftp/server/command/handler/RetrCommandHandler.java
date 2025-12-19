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

public class RetrCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "RETR";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("Missing file name.")
                    .build();
        }

        Path file;
        try {
            file = PathResolver.resolve(session, argument);
        } catch (SecurityException e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Access denied.")
                    .build();
        }

        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            return FtpResponse.builder()
                    .code(550)
                    .message("File not found.")
                    .build();
        }

        try (
                Socket dataConnection = session.getPassiveDataSocket().accept();
                InputStream in = Files.newInputStream(file);
                OutputStream out = dataConnection.getOutputStream()
        ) {
            in.transferTo(out);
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
