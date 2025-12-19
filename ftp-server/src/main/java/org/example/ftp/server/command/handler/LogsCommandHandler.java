package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.log.ServerLogService;
import org.example.ftp.server.session.FtpSession;

public class LogsCommandHandler extends AbstractCommandHandler {

    @Override
    public String getCommandName() {
        return "LOGS";
    }

    @Override
    protected FtpResponse execute(FtpSession session, String argument) {
        String joined = String.join("\n", ServerLogService.getLogs());

        return FtpResponse.builder()
                .code(200)
                .message(joined)
                .build();
    }

    @Override
    protected FtpResponse notAllowed() {
        return FtpResponse.builder()
                .code(550)
                .message("Logs not available.")
                .build();
    }
}
