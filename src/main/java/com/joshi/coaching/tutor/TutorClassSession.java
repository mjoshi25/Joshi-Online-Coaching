package com.joshi.coaching.tutor;

import java.time.Instant;
import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Scheduled classroom session attached to an active parent-tutor agreement. */
@Document(collection="tutor_class_sessions")
public class TutorClassSession {
 @Id private String id;
 @Indexed private String agreementId;
 @Indexed private String parentUserId;
 @Indexed private String tutorUserId;
 private String studentDisplayName, subject, title, description, mode, meetingUrl, status="SCHEDULED";
 private LocalDateTime startsAt;
 private int durationMinutes=60;
 private Instant createdAt=Instant.now(), updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getAgreementId(){return agreementId;} public void setAgreementId(String v){agreementId=v;}
 public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getStudentDisplayName(){return studentDisplayName;} public void setStudentDisplayName(String v){studentDisplayName=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getMode(){return mode;} public void setMode(String v){mode=v;}
 public String getMeetingUrl(){return meetingUrl;} public void setMeetingUrl(String v){meetingUrl=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public LocalDateTime getStartsAt(){return startsAt;} public void setStartsAt(LocalDateTime v){startsAt=v;}
 public int getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(int v){durationMinutes=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
