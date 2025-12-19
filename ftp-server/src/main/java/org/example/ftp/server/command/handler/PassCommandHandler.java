package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpReplyCode;
import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class PassCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "PASS";
    }


    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (session.getPendingUsername() == null) {
            return notAllowed();
        }

        session.authenticate(session.getPendingUsername());

        return FtpResponse.builder()
                .code(FtpReplyCode.USER_LOGGED_IN.getCode())
                .message("User logged in, proceed.")
                .build();


    }


    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(FtpReplyCode.NOT_LOGGED_IN.getCode())
                .message("Login with USER first.")
                .build();



    }
}
