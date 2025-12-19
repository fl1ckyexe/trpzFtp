package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class TypeCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "RETR";
    }


    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        return FtpResponse.builder()
                .code(200)
                .message("Type set to " + (argument != null ? argument : "I") + ".")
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
