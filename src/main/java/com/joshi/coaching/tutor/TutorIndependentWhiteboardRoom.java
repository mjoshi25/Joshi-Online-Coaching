package com.joshi.coaching.tutor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="tutor_independent_whiteboard_rooms")
public class TutorIndependentWhiteboardRoom {
 @Id private String id;
 private String tutorUserId;
 private String title;
 private String purpose;
 private String inviteCode;
 private List<String> participantUserIds=new ArrayList<>();
 private boolean active=true;
 private Instant createdAt=Instant.now();
 private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getPurpose(){return purpose;} public void setPurpose(String v){purpose=v;}
 public String getInviteCode(){return inviteCode;} public void setInviteCode(String v){inviteCode=v;}
 public List<String> getParticipantUserIds(){return participantUserIds;} public void setParticipantUserIds(List<String> v){participantUserIds=v==null?new ArrayList<>():v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
