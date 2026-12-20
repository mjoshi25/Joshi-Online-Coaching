package com.joshi.coaching.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Weekly availability published by a verified teacher. */
@Document(collection="tutor_availability")
public class TutorAvailability {
 @Id private String id;
 @Indexed private String tutorProfileId;
 @Indexed private String tutorUserId;
 private String dayOfWeek;
 private String startTime;
 private String endTime;
 private String teachingMode="BOTH";
 private boolean active=true;
 private Instant createdAt=Instant.now();
 private Instant updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getTutorProfileId(){return tutorProfileId;} public void setTutorProfileId(String v){tutorProfileId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getDayOfWeek(){return dayOfWeek;} public void setDayOfWeek(String v){dayOfWeek=v;}
 public String getStartTime(){return startTime;} public void setStartTime(String v){startTime=v;}
 public String getEndTime(){return endTime;} public void setEndTime(String v){endTime=v;}
 public String getTeachingMode(){return teachingMode;} public void setTeachingMode(String v){teachingMode=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
