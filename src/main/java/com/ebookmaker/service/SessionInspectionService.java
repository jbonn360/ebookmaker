package com.ebookmaker.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.openjdk.jol.info.ClassLayout;
import org.springframework.stereotype.Service;

import com.ebookmaker.config.HttpSessionConfig;

@Service
public class SessionInspectionService {
    private final HttpSessionConfig sessionConfig;

    public SessionInspectionService(final HttpSessionConfig sessionConfig) {
        this.sessionConfig = sessionConfig;
    }

    public List<String> getActiveSessionDescriptions() {
        final var sessions = sessionConfig.getActiveSessions();
        final var descriptions = new ArrayList<String>(sessions.size());
        for (final var session : sessions) {
            final var created = LocalDateTime.ofInstant(Instant.ofEpochMilli(session.getCreationTime()),
                    ZoneId.systemDefault());
            final var duration = Duration.between(created, LocalDateTime.now());
            final var memoryUsed = ClassLayout.parseInstance(session).instanceSize();
            descriptions.add(String.format("Created on: %s, duration: %smin(s), memory used: %db",
                    created, duration.toMinutes(), memoryUsed));
        }
        return descriptions;
    }
}
