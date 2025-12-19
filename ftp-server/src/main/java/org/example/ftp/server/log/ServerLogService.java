package org.example.ftp.server.log;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ServerLogService {

    private static final List<String> LOGS = new ArrayList<>();

    public static synchronized void log(String message) {
        String line = "[" + LocalDateTime.now() + "] " + message;

        // ✅ ТОЛЬКО консоль
        System.out.println(line);

        // ✅ ТОЛЬКО память
        LOGS.add(line);

        // ❌ НИКАКИХ socket / writer / session здесь быть НЕ должно
    }

    public static synchronized List<String> getLogs() {
        return new ArrayList<>(LOGS); // копия!
    }
}
