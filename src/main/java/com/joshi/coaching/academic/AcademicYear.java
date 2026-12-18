package com.joshi.coaching.academic;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_academic_years")
public class AcademicYear {
    @Id private String id;
    private String name;
    private String startDate;
    private String endDate;
    private String status = "ACTIVE";
    private Instant createdAt = Instant.now();
    public String getId(){ return id; }
    public void setId(String value){ id=value; }
    public String getName(){ return name; }
    public void setName(String value){ name=value; }
    public String getStartDate(){ return startDate; }
    public void setStartDate(String value){ startDate=value; }
    public String getEndDate(){ return endDate; }
    public void setEndDate(String value){ endDate=value; }
    public String getStatus(){ return status; }
    public void setStatus(String value){ status=value; }
    public Instant getCreatedAt(){ return createdAt; }
    public void setCreatedAt(Instant value){ createdAt=value; }
}
