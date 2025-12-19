package org.example.ftp.server.command.handler;


import org.example.ftp.common.protocol.FtpReplyCode;
import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

public class UserCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "USER";
    }



    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        if (argument == null || argument.isBlank()) {
            return FtpResponse.builder()
                    .code(501)
                    .message("Syntax error in parameters.")
                    .build();
        }

        session.setPendingUsername(argument);
        return FtpResponse.builder()
                .code(FtpReplyCode.USERNAME_OK.getCode())
                .message("User name okay, need password.")
                .build();


    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(FtpReplyCode.NOT_LOGGED_IN.getCode())
                .message("Not allowed.")
                .build();

    }
}
