package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpReplyCode;
import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.session.FtpSession;

import java.nio.file.Path;

public class PwdCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "PWD";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {

        Path home = session.getHomeDirectory();
        Path current = session.getCurrentDirectory();

        Path relative = home.relativize(current);
        String ftpPath = relative.toString().replace('\\', '/');

        if (ftpPath.isEmpty()) {
            ftpPath = "/";
        } else {
            ftpPath = "/" + ftpPath;
        }

        return FtpResponse.builder()
                .code(FtpReplyCode.PATHNAME_CREATED.getCode())
                .message("\"" + ftpPath + "\"")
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
