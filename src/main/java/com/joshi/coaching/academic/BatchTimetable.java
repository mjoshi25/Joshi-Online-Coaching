package com.joshi.coaching.academic;

import java.time.*;
import java.util.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_timetables")
public class BatchTimetable {
    @Id private String id;
    private String batchId;
    private String batchName;
    private List<String> days = new ArrayList<>();
    private String startTime;
    private String endTime;
    private String effectiveFrom;
    private String effectiveTo;
    private String mode = "ONLINE";
    private String meetingUrl;
    private String room;
    private String status = "ACTIVE";
    private Instant createdAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getBatchName(){return batchName;} public void setBatchName(String v){batchName=v;}
    public List<String> getDays(){return days;} public void setDays(List<String> v){days=v;}
    public String getStartTime(){return startTime;} public void setStartTime(String v){startTime=v;}
    public String getEndTime(){return endTime;} public void setEndTime(String v){endTime=v;}
    public String getEffectiveFrom(){return effectiveFrom;} public void setEffectiveFrom(String v){effectiveFrom=v;}
    public String getEffectiveTo(){return effectiveTo;} public void setEffectiveTo(String v){effectiveTo=v;}
    public String getMode(){return mode;} public void setMode(String v){mode=v;}
    public String getMeetingUrl(){return meetingUrl;} public void setMeetingUrl(String v){meetingUrl=v;}
    public String getRoom(){return room;} public void setRoom(String v){room=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
