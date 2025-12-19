package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.command.FtpCommandHandler;
import org.example.ftp.server.command.visitor.CommandVisitor;
import org.example.ftp.server.log.ServerLogService;
import org.example.ftp.server.session.FtpSession;
import org.example.ftp.server.session.memento.SessionMemento;

import static org.example.ftp.server.log.ServerLogService.log;

public abstract class AbstractCommandHandler implements FtpCommandHandler {

    public final FtpResponse handle(FtpSession session, String commandLine) {

        if (commandLine == null || commandLine.isBlank()) {
            return FtpResponse.builder()
                    .code(500)
                    .message("Empty command")
                    .build();
        }

        log(session, commandLine);

        SessionMemento snapshot = session.save();

        if (!checkState(session)) {
            return notAllowed();
        }

        try {
            return execute(session, extractArgument(commandLine));
        } catch (Exception e) {
            session.restore(snapshot);
            return FtpResponse.builder()
                    .code(451)
                    .message("Requested action aborted. Local error.")
                    .build();
        }
    }
    protected void log(FtpSession session, String commandLine) {
        String safeUser =
                session == null
                        ? "unknown-session"
                        : session.getUsername() != null
                        ? session.getUsername()
                        : session.getPendingUsername() != null
                        ? session.getPendingUsername()
                        : "anonymous";

        ServerLogService.log(safeUser + " >> " + commandLine.trim());
    }

    @Override
    public void accept(CommandVisitor visitor) {
        visitor.visit(this);
    }






    protected boolean checkState(FtpSession session) {
        return session.getState().canExecute(getCommandName());
    }

    public abstract String getCommandName();


    protected abstract FtpResponse execute(FtpSession session, String argument);
    protected abstract FtpResponse notAllowed();

    protected String extractArgument(String commandLine) {
        int idx = commandLine.indexOf(' ');
        return idx > 0 ? commandLine.substring(idx + 1) : null;
    }
}
