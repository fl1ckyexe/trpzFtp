package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class OptsCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "OPTS";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {

        if ("UTF8 ON".equalsIgnoreCase(argument)) {
            return FtpResponse.builder()
                    .code(200)
                    .message("UTF8 mode enabled.")
                    .build();
        }

        return FtpResponse.builder()
                .code(502)
                .message("Option not supported.")
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(502)
                .message("Option not supported.")
                .build();
    }
}
