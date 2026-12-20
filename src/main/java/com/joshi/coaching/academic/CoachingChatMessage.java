package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="coaching_chat_messages")
public class CoachingChatMessage {
    @Id private String id;
    private String batchId;
    private String scope;
    private String guardianUserId;
    private String senderUserId;
    private String senderName;
    private String senderRole;
    private String body;
    private Instant sentAt=Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getScope(){return scope;} public void setScope(String v){scope=v;}
    public String getGuardianUserId(){return guardianUserId;} public void setGuardianUserId(String v){guardianUserId=v;}
    public String getSenderUserId(){return senderUserId;} public void setSenderUserId(String v){senderUserId=v;}
    public String getSenderName(){return senderName;} public void setSenderName(String v){senderName=v;}
    public String getSenderRole(){return senderRole;} public void setSenderRole(String v){senderRole=v;}
    public String getBody(){return body;} public void setBody(String v){body=v;}
    public Instant getSentAt(){return sentAt;} public void setSentAt(Instant v){sentAt=v;}
}
