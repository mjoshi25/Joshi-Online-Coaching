package com.joshi.coaching.service;

import com.joshi.coaching.model.AdminAuditEvent;
import com.joshi.coaching.repository.AdminAuditEventRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminAuditService {
    private final AdminAuditEventRepository events;
    public AdminAuditService(AdminAuditEventRepository events) { this.events = events; }

    public void record(String actor, String action, String targetType, String targetId, String summary) {
        AdminAuditEvent event = new AdminAuditEvent();
        event.setActorEmail(StringUtils.hasText(actor) ? actor.trim().toLowerCase() : "system");
        event.setAction(action);
        event.setTargetType(targetType);
        event.setTargetId(targetId);
        event.setSummary(summary);
        event.setCreatedAt(Instant.now());
        events.save(event);
    }
}
