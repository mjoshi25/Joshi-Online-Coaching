package com.joshi.coaching.academic;

import java.time.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "coaching_batch_sessions")
public class BatchClassSession {
    @Id private String id;
    private String batchId;
    private String batchName;
    private String timetableId;
    private String sessionDate;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String mode = "ONLINE";
    private String meetingUrl;
    private String room;
    private String status = "SCHEDULED";
    private boolean reminderSent;
    private String teacherAttendanceStatus = "PENDING";
    private String teacherAttendanceMarkedBy;
    private Instant teacherAttendanceMarkedAt;
    private Instant createdAt = Instant.now();
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getBatchId(){return batchId;} public void setBatchId(String v){batchId=v;}
    public String getBatchName(){return batchName;} public void setBatchName(String v){batchName=v;}
    public String getTimetableId(){return timetableId;} public void setTimetableId(String v){timetableId=v;}
    public String getSessionDate(){return sessionDate;} public void setSessionDate(String v){sessionDate=v;}
    public String getDayOfWeek(){return dayOfWeek;} public void setDayOfWeek(String v){dayOfWeek=v;}
    public String getStartTime(){return startTime;} public void setStartTime(String v){startTime=v;}
    public String getEndTime(){return endTime;} public void setEndTime(String v){endTime=v;}
    public String getMode(){return mode;} public void setMode(String v){mode=v;}
    public String getMeetingUrl(){return meetingUrl;} public void setMeetingUrl(String v){meetingUrl=v;}
    public String getRoom(){return room;} public void setRoom(String v){room=v;}
    public String getTeacherAttendanceStatus(){return teacherAttendanceStatus;} public void setTeacherAttendanceStatus(String v){teacherAttendanceStatus=v;}
    public String getTeacherAttendanceMarkedBy(){return teacherAttendanceMarkedBy;} public void setTeacherAttendanceMarkedBy(String v){teacherAttendanceMarkedBy=v;}
    public Instant getTeacherAttendanceMarkedAt(){return teacherAttendanceMarkedAt;} public void setTeacherAttendanceMarkedAt(Instant v){teacherAttendanceMarkedAt=v;}
    public boolean isReminderSent(){return reminderSent;} public void setReminderSent(boolean v){reminderSent=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
