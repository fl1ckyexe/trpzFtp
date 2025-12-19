package org.example.ftp.server.session;

import org.example.ftp.common.protocol.FtpResponse;


public interface SessionState {
    boolean canExecute(String command);
}