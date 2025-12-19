package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

public class PasvCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "PASV";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        try {
            session.openPassiveDataSocket();
            ServerSocket dataSocket = session.getPassiveDataSocket();

            InetAddress address = InetAddress.getLocalHost();
            int port = dataSocket.getLocalPort();

            int p1 = port / 256;
            int p2 = port % 256;

            String ip = address.getHostAddress().replace('.', ',');

            return FtpResponse.builder()
                    .code(227)
                    .message("Entering Passive Mode (" + ip + "," + p1 + "," + p2 + ").")
                    .build();



        } catch (IOException e) {
            return FtpResponse.builder()
                    .code(425)
                    .message("Can't open passive connection.")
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
