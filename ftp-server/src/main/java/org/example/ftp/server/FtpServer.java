package org.example.ftp.server;

import org.example.ftp.server.session.FtpSession;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;


public class FtpServer {

    private final int port;

    public FtpServer(int port) {
        this.port = port;
    }

    public void start() {
        Path ftpRoot = Path.of("ftp-root").toAbsolutePath().normalize();

        System.out.println("FTP Server starting on port " + port);

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getRemoteSocketAddress());

                // пока один клиент = один поток (нормально для курсовой)
                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to start FTP server", e);
        }
    }

    private void handleClient(Socket socket) {
        try (
                socket;
                PrintWriter out = new PrintWriter(
                        new OutputStreamWriter(
                                socket.getOutputStream(),
                                StandardCharsets.UTF_8
                        ),
                        true
                );

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

        ) {
            out.print("220 FTP Server Ready\r\n");
            out.flush();

            Path ftpRoot = Path.of("ftp-root").toAbsolutePath().normalize();
            FtpSession session = new FtpSession(out, ftpRoot);

            String line;
            while ((line = in.readLine()) != null) {
                session.handle(line);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
