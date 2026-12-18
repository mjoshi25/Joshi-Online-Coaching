package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_academic_subjects")
public class AcademicSubject {
    @Id private String id;
    private String classId;
    private String className;
    private String name;
    private String code;
    private String description;
    private boolean active = true;
    private Instant createdAt = Instant.now();
    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getClassId(){ return classId; }
    public void setClassId(String value){ classId=value; }
    public String getClassName(){ return className; }
    public void setClassName(String value){ className=value; }
    public String getName(){ return name; }
    public void setName(String value){ name=value; }
    public String getCode(){ return code; }
    public void setCode(String value){ code=value; }
    public String getDescription(){ return description; }
    public void setDescription(String value){ description=value; }
    public boolean isActive(){ return active; }
    public void setActive(boolean value){ active=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
