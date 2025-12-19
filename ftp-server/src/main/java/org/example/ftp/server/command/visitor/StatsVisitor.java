package org.example.ftp.server.command.visitor;

import org.example.ftp.server.command.handler.AbstractCommandHandler;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class StatsVisitor implements CommandVisitor {

    private final ConcurrentHashMap<String, AtomicInteger> stats =
            new ConcurrentHashMap<>();

    @Override
    public void visit(AbstractCommandHandler handler) {
        stats.computeIfAbsent(
                handler.getCommandName(),
                k -> new AtomicInteger()
        ).incrementAndGet();
    }

    public int getCount(String command) {
        return stats.getOrDefault(command, new AtomicInteger(0)).get();
    }
}
