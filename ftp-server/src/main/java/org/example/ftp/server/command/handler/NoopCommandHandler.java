package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class NoopCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "NOOP";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        return FtpResponse.builder()
                .code(200)
                .message("OK.")
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(200)
                .message("OK.")
                .build();

    }
}
