package com.joshi.coaching.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Records high-level administrative changes without storing passwords or sensitive document contents. */
@Document(collection = "admin_audit_events")
public class AdminAuditEvent {
    @Id private String id;
    @Indexed private String actorEmail;
    @Indexed private String action;
    private String targetType;
    private String targetId;
    private String summary;
    @Indexed private Instant createdAt = Instant.now();

    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getActorEmail(){ return actorEmail; }
    public void setActorEmail(String value){ actorEmail=value; }
    public String getAction(){ return action; }
    public void setAction(String value){ action=value; }
    public String getTargetType(){ return targetType; }
    public void setTargetType(String value){ targetType=value; }
    public String getTargetId(){ return targetId; }
    public void setTargetId(String value){ targetId=value; }
    public String getSummary(){ return summary; }
    public void setSummary(String value){ summary=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
