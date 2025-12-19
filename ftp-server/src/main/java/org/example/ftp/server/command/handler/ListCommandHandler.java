package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.fs.PathResolver;
import org.example.ftp.server.fs.ListFormatter;
import org.example.ftp.server.session.FtpSession;

import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ListCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "LIST/MLSD";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {

        Path dir;
        try {
            dir = PathResolver.resolve(session, argument);
        } catch (SecurityException e) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Access denied.")
                    .build();
        }

        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            return FtpResponse.builder()
                    .code(550)
                    .message("Not a directory.")
                    .build();
        }

        try (
                Socket dataConnection = session.getPassiveDataSocket().accept();
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(
                                dataConnection.getOutputStream(),
                                StandardCharsets.UTF_8
                        )

                )
        ) {
            System.out.println("LIST DIR = " + dir);
            System.out.println("EXISTS = " + Files.exists(dir));
            System.out.println("IS DIR = " + Files.isDirectory(dir));

            Files.list(dir)
                    .map(ListFormatter::format)
                    .forEach(out::println);

        } catch (Exception e) {
            return FtpResponse.builder()
                    .code(426)
                    .message("Connection closed; transfer aborted.")
                    .build();
        } finally {
            try {
                session.closePassiveDataSocket();
            } catch (Exception ignored) {}
        }

        return FtpResponse.builder()
                .code(226)
                .message("Directory send OK.")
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
