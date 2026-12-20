package com.joshi.coaching.marketing;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="learning_competitions")
public class LearningCompetition {
 @Id private String id;
 @Indexed private String status="DRAFT";
 private String title,description,grade,subject,prizeDescription;
 private LocalDate startDate,endDate;
 private Instant createdAt=Instant.now(),updatedAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getGrade(){return grade;} public void setGrade(String v){grade=v;}
 public String getSubject(){return subject;} public void setSubject(String v){subject=v;}
 public String getPrizeDescription(){return prizeDescription;} public void setPrizeDescription(String v){prizeDescription=v;}
 public LocalDate getStartDate(){return startDate;} public void setStartDate(LocalDate v){startDate=v;}
 public LocalDate getEndDate(){return endDate;} public void setEndDate(LocalDate v){endDate=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
 public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
