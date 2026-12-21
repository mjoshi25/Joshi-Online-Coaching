package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="admin_support_messages")
public class AdminSupportMessage {
    @Id private String id;
    private String participantUserId;
    private String senderUserId;
    private String senderName;
    private String senderRole;
    private String body;
    private String attachmentUrl;
    private String attachmentName;
    private Instant sentAt=Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getParticipantUserId(){return participantUserId;} public void setParticipantUserId(String v){participantUserId=v;}
    public String getSenderUserId(){return senderUserId;} public void setSenderUserId(String v){senderUserId=v;}
    public String getSenderName(){return senderName;} public void setSenderName(String v){senderName=v;}
    public String getSenderRole(){return senderRole;} public void setSenderRole(String v){senderRole=v;}
    public String getBody(){return body;} public void setBody(String v){body=v;}
    public String getAttachmentUrl(){return attachmentUrl;} public void setAttachmentUrl(String v){attachmentUrl=v;}
    public String getAttachmentName(){return attachmentName;} public void setAttachmentName(String v){attachmentName=v;}
    public Instant getSentAt(){return sentAt;} public void setSentAt(Instant v){sentAt=v;}
}
