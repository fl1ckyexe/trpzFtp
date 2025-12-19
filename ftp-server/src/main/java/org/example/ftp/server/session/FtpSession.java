package org.example.ftp.server.session;

import org.example.ftp.common.protocol.FtpResponse;
import org.example.ftp.server.command.handler.CommandDispatcher;
import org.example.ftp.server.session.memento.SessionMemento;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;

public class FtpSession {

    // =========================
    // Authentication
    // =========================
    private String pendingUsername;
    private String username;
    private boolean authenticated;

    // =========================
    // Filesystem (ftp-root, jail)
    // =========================
    private final Path ftpRoot;
    private Path homeDirectory;
    private Path currentDirectory;

    // =========================
    // Passive data connection
    // =========================
    private ServerSocket passiveDataSocket;

    // =========================
    // State & IO
    // =========================
    private SessionState state;
    private final PrintWriter writer;
    private final CommandDispatcher dispatcher = new CommandDispatcher();

    // =========================
    // Constructor
    // =========================
    // =========================

    public FtpSession(PrintWriter writer, Path ftpRoot) {
        this.writer = writer;
        this.ftpRoot = ftpRoot;
        this.state = new UnauthenticatedState();
        this.authenticated = false;
    }

    // =========================
    // Main entry point
    // =========================
    public void handle(String commandLine) {
        FtpResponse response = dispatcher.dispatch(this, commandLine);
        writer.print(response.toProtocolString());
        writer.flush();
    }

    // =====================================================
    // Authentication API
    // =====================================================

    public boolean isAuthenticated() {
        return authenticated;
    }

    public void setPendingUsername(String username) {
        this.pendingUsername = username;
    }

    public String getPendingUsername() {
        return pendingUsername;
    }

    public String getUsername() {
        return username;
    }

    public void authenticate(String username) {
        this.username = username;
        this.pendingUsername = null;
        this.authenticated = true;
        this.state = new AuthenticatedState();

        try {
            this.homeDirectory = ftpRoot
                    .resolve("users")
                    .resolve(username)
                    .normalize()
                    .toAbsolutePath();

            Files.createDirectories(this.homeDirectory);

            this.currentDirectory = this.homeDirectory;

            System.out.println("HOME DIR = " + homeDirectory);
            System.out.println("EXISTS = " + Files.exists(homeDirectory));

        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize home directory", e);
        }
    }



    // =====================================================
    // Filesystem (jail)
    // =====================================================

    public Path getFtpRoot() {
        return ftpRoot;
    }

    public Path getHomeDirectory() {
        return homeDirectory;
    }

    public Path getCurrentDirectory() {
        return currentDirectory;
    }

    public void setCurrentDirectory(Path currentDirectory) {
        this.currentDirectory = currentDirectory;
    }

    // =====================================================
    // Passive data connection
    // =====================================================

    public void openPassiveDataSocket() throws IOException {
        passiveDataSocket = new ServerSocket(0); // OS chooses free port
    }

    public ServerSocket getPassiveDataSocket() {
        return passiveDataSocket;
    }

    public void closePassiveDataSocket() throws IOException {
        if (passiveDataSocket != null) {
            passiveDataSocket.close();
            passiveDataSocket = null;
        }
    }

    // =====================================================
    // State
    // =====================================================

    public SessionState getState() {
        return state;
    }

    public void setState(SessionState state) {
        this.state = state;
    }
    // =====================================================
    // Memento
    // =====================================================



    public SessionMemento save() {
        return new SessionMemento(
                state,
                pendingUsername,
                username,
                authenticated,
                currentDirectory,
                homeDirectory,
                passiveDataSocket
        );
    }

    public void restore(SessionMemento m) {
        this.state = m.getState();
        this.pendingUsername = m.getPendingUsername();
        this.username = m.getUsername();
        this.authenticated = m.isAuthenticated();
        this.currentDirectory = m.getCurrentDirectory();
        this.homeDirectory = m.getHomeDirectory();
        this.passiveDataSocket = m.getPassiveDataSocket();
    }

}
