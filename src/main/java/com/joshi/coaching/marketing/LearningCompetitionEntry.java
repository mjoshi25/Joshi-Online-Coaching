package com.joshi.coaching.marketing;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="learning_competition_entries")
@CompoundIndex(name="competition_learner_unique",def="{'competitionId':1,'learnerProfileId':1}",unique=true)
public class LearningCompetitionEntry {
 @Id private String id;
 private String competitionId,learnerProfileId,parentUserId,learnerName,status="REGISTERED";
 private Instant createdAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getCompetitionId(){return competitionId;} public void setCompetitionId(String v){competitionId=v;}
 public String getLearnerProfileId(){return learnerProfileId;} public void setLearnerProfileId(String v){learnerProfileId=v;}
 public String getParentUserId(){return parentUserId;} public void setParentUserId(String v){parentUserId=v;}
 public String getLearnerName(){return learnerName;} public void setLearnerName(String v){learnerName=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
