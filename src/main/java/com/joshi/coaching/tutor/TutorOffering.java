package com.joshi.coaching.tutor;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Public teacher catalogue entry: one class, one subject and its advertised hourly fee. */
@Document(collection="tutor_offerings")
public class TutorOffering {
 @Id private String id;
 @Indexed private String tutorProfileId;
 @Indexed private String tutorUserId;
 @Indexed private String className;
 @Indexed private String subject;
 private long hourlyFeeRupees;
 private String teachingMode="BOTH";
 private boolean active=true;
 private Instant createdAt=Instant.now(), updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getTutorProfileId(){return tutorProfileId;} public void setTutorProfileId(String v){tutorProfileId=v;}
 public String getTutorUserId(){return tutorUserId;} public void setTutorUserId(String v){tutorUserId=v;}
 public String getClassName(){return className;} public void setClassName(String v){className=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public long getHourlyFeeRupees(){return hourlyFeeRupees;} public void setHourlyFeeRupees(long v){hourlyFeeRupees=v;}
 public String getTeachingMode(){return teachingMode;} public void setTeachingMode(String v){teachingMode=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
