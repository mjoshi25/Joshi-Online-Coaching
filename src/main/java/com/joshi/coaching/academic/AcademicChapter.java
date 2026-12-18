package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_academic_chapters")
public class AcademicChapter {
    @Id private String id;
    private String subjectId;
    private String subjectName;
    private String title;
    private int sequence = 1;
    private String description;
    private boolean active = true;
    private Instant createdAt = Instant.now();
    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getSubjectId(){ return subjectId; }
    public void setSubjectId(String value){ subjectId=value; }
    public String getSubjectName(){ return subjectName; }
    public void setSubjectName(String value){ subjectName=value; }
    public String getTitle(){ return title; }
    public void setTitle(String value){ title=value; }
    public int getSequence(){ return sequence; }
    public void setSequence(int value){ sequence=value; }
    public String getDescription(){ return description; }
    public void setDescription(String value){ description=value; }
    public boolean isActive(){ return active; }
    public void setActive(boolean value){ active=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
