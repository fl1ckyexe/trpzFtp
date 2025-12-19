package org.example.ftp.server.command.handler;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.command.visitor.CommandVisitor;
import org.example.ftp.server.command.visitor.LoggingVisitor;
import org.example.ftp.server.command.visitor.StatsVisitor;
import org.example.ftp.server.session.FtpSession;

import java.util.HashMap;
import java.util.Map;

public class CommandDispatcher {

    private final Map<String, AbstractCommandHandler> handlers = new HashMap<>();

    private final CommandVisitor loggingVisitor = new LoggingVisitor();
    private final CommandVisitor statsVisitor = new StatsVisitor();

    public CommandDispatcher() {
        handlers.put("USER", new UserCommandHandler());
        handlers.put("PASS", new PassCommandHandler());
        handlers.put("PWD",  new PwdCommandHandler());
        handlers.put("QUIT", new QuitCommandHandler());
        handlers.put("TYPE", new TypeCommandHandler());
        handlers.put("NOOP", new NoopCommandHandler());
        handlers.put("PASV", new PasvCommandHandler());
        handlers.put("LIST", new ListCommandHandler());
        handlers.put("CWD", new CwdCommandHandler());
        handlers.put("CDUP", new CwdCommandHandler());
        handlers.put("RETR", new RetrCommandHandler());
        handlers.put("STOR", new StorCommandHandler());
        handlers.put("MKD", new MkdCommandHandler());
        handlers.put("MLSD", new ListCommandHandler());
        handlers.put("DELE", new DeleCommandHandler());
        handlers.put("RMD", new RmdCommandHandler());
        handlers.put("LOGS", new LogsCommandHandler());
        handlers.put("EPSV", new EpsvCommandHandler());
        handlers.put("EPRT", new EpsvCommandHandler());
        handlers.put("OPTS", new OptsCommandHandler());
        handlers.put("FEAT", new FeatCommandHandler());


    }

    public FtpResponse dispatch(FtpSession session, String line) {

        if (line == null || line.isBlank()) {
            return FtpResponse.builder()
                    .code(500)
                    .message("Empty command")
                    .build();
        }

        String command;
        int space = line.indexOf(' ');

        if (space > 0) {
            command = line.substring(0, space).toUpperCase();
        } else {
            command = line.toUpperCase();
        }

        AbstractCommandHandler handler = handlers.get(command);

        if (handler == null) {
            return FtpResponse.builder()
                    .code(502)
                    .message("Command not implemented.")
                    .build();
        }

        handler.accept(loggingVisitor);
        handler.accept(statsVisitor);

        return handler.handle(session, line);
    }
}
