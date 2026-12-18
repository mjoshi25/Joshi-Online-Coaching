package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_academic_classes")
public class AcademicClass {
    @Id private String id;
    private String board;
    private String grade;
    private String displayName;
    private String description;
    private boolean active = true;
    private Instant createdAt = Instant.now();
    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getBoard(){ return board; }
    public void setBoard(String value){ board=value; }
    public String getGrade(){ return grade; }
    public void setGrade(String value){ grade=value; }
    public String getDisplayName(){ return displayName; }
    public void setDisplayName(String value){ displayName=value; }
    public String getDescription(){ return description; }
    public void setDescription(String value){ description=value; }
    public boolean isActive(){ return active; }
    public void setActive(boolean value){ active=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
