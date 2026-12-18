package com.joshi.coaching.tutor;
import java.time.Instant;
public class TutorEngagementMessage {
 private String senderUserId; private String senderRole; private String body; private Instant sentAt=Instant.now();
 public TutorEngagementMessage(){}
 public TutorEngagementMessage(String id,String role,String body){this.senderUserId=id;this.senderRole=role;this.body=body;this.sentAt=Instant.now();}
 public String getSenderUserId(){return senderUserId;} public void setSenderUserId(String v){senderUserId=v;}
 public String getSenderRole(){return senderRole;} public void setSenderRole(String v){senderRole=v;}
 public String getBody(){return body;} public void setBody(String v){body=v;}
 public Instant getSentAt(){return sentAt;} public void setSentAt(Instant v){sentAt=v;}
}
