package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class QuitCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "QUIT";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        return FtpResponse.builder()
                .code(221)
                .message("Goodbye.")
                .build();

    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(221)
                .message("Goodbye.")
                .build();
    }
}
