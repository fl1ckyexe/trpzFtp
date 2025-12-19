package org.example.ftp.client.fx.net;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class FtpClient {

    private final String host;
    private final int port;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private String username;
    private boolean connected = false;

    public FtpClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    // ================== CONNECT ==================
    public void connect() throws IOException {
        socket = new Socket(host, port);

        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);

        String greeting = in.readLine();
        if (!greeting.startsWith("220")) {
            throw new IOException("Bad greeting: " + greeting);
        }

        connected = true;
    }

    private void checkConnected() {
        if (!connected) {
            throw new IllegalStateException("Not connected to server");
        }
    }

    // ================== LOGIN ==================
    public synchronized boolean login(String user, String pass) {
        checkConnected();

        try {
            send("USER " + user);
            if (!read().startsWith("331")) return false;

            send("PASS " + pass);
            if (!read().startsWith("230")) return false;

            this.username = user;
            return true;

        } catch (IOException e) {
            return false;
        }
    }

    // ================== SIMPLE COMMAND ==================
    public synchronized String sendAndRead(String command) throws IOException {
        checkConnected();
        send(command);
        return read();
    }

    // ================== PWD ==================
    public synchronized String pwd() throws IOException {
        checkConnected();
        send("PWD");

        String resp = read();
        int first = resp.indexOf('"');
        int last = resp.lastIndexOf('"');

        return resp.substring(first + 1, last);
    }

    // ================== CWD ==================
    public synchronized void cwd(String dir) throws IOException {
        checkConnected();
        send("CWD " + dir);
        read();
    }

    // ================== LIST ==================
    public synchronized List<String> list() throws IOException {
        checkConnected();

        // PASV
        send("PASV");
        String resp = read();
        if (!resp.startsWith("227")) {
            throw new IOException("PASV failed: " + resp);
        }

        int l = resp.indexOf('(');
        int r = resp.indexOf(')');
        String[] p = resp.substring(l + 1, r).split(",");

        String dataHost = p[0]+"."+p[1]+"."+p[2]+"."+p[3];
        int dataPort = Integer.parseInt(p[4]) * 256 + Integer.parseInt(p[5]);

        Socket dataSocket = new Socket(dataHost, dataPort);
        BufferedReader dataIn = new BufferedReader(
                new InputStreamReader(dataSocket.getInputStream())
        );

        send("LIST");

        List<String> result = new ArrayList<>();
        String line;
        while ((line = dataIn.readLine()) != null) {
            result.add(line);
        }

        dataSocket.close();
        read(); // 226

        return result;
    }

    // ================== QUIT ==================
    public synchronized void disconnect() {
        if (!connected) return;

        try {
            send("QUIT");
            socket.close();
        } catch (IOException ignored) {}

        connected = false;
    }

    // ================== LOW LEVEL ==================
    private void send(String cmd) {
        out.println(cmd);
    }

    private String read() throws IOException {
        return in.readLine();
    }

    // ================== GETTERS ==================
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(username);
    }

    public String getUsername() {
        return username;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
