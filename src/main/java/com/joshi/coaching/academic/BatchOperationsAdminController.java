package com.joshi.coaching.academic;

import com.joshi.coaching.service.AdminAuditService;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.tutor.TutorStudentProfile;
import com.joshi.coaching.tutor.TutorStudentProfileRepository;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/attendance")
public class BatchOperationsAdminController {
    private final CoachingBatchRepository batches;
    private final BatchTimetableRepository timetables;
    private final BatchClassSessionRepository sessions;
    private final BatchAttendanceRepository attendance;
    private final BatchEnrollmentRepository enrollments;
    private final TutorStudentProfileRepository students;
    private final NotificationService notifications;
    private final AdminAuditService audit;

    public BatchOperationsAdminController(CoachingBatchRepository batches, BatchTimetableRepository timetables,
            BatchClassSessionRepository sessions, BatchAttendanceRepository attendance,
            BatchEnrollmentRepository enrollments, TutorStudentProfileRepository students,
            NotificationService notifications, AdminAuditService audit) {
        this.batches=batches; this.timetables=timetables; this.sessions=sessions; this.attendance=attendance;
        this.enrollments=enrollments; this.students=students; this.notifications=notifications; this.audit=audit;
    }

    @GetMapping
    public String index(@RequestParam(required=false) String date,@RequestParam(required=false) String month, Model m) {
        LocalDate selected=StringUtils.hasText(date)?LocalDate.parse(date):LocalDate.now();
        List<BatchClassSession> day=sessions.findBySessionDateBetweenOrderBySessionDateAscStartTimeAsc(selected.toString(),selected.toString());
        String selectedMonth=StringUtils.hasText(month)?month:selected.toString().substring(0,7);
        Map<String,Long> monthlyCounts=new LinkedHashMap<>();
        for(String status:List.of("PRESENT","ABSENT","LATE","EXCUSED","PENDING")) monthlyCounts.put(status,0L);
        for(BatchClassSession ms:sessions.findAllByOrderByCreatedAtDesc()) {
            if(ms.getSessionDate()!=null&&ms.getSessionDate().startsWith(selectedMonth))
                for(BatchAttendance a:attendance.findBySessionId(ms.getId())) monthlyCounts.computeIfPresent(a.getStatus(),(k,v)->v+1);
        }
        m.addAttribute("selectedMonth",selectedMonth); m.addAttribute("monthlyCounts",monthlyCounts);
        m.addAttribute("selectedDate",selected.toString()); m.addAttribute("sessions",day);
        m.addAttribute("batches",batches.findAllByOrderByCreatedAtDesc());
        m.addAttribute("allSessions",sessions.findAllByOrderByCreatedAtDesc());
        Map<String,List<BatchAttendance>> attendanceBySession=new HashMap<>();
        for(BatchClassSession session:day) attendanceBySession.put(session.getId(),attendance.findBySessionId(session.getId()));
        m.addAttribute("attendanceBySession",attendanceBySession); m.addAttribute("pageTitle","Attendance and class operations");
        return "admin/attendance";
    }

    @PostMapping("/generate")
    public String generate(@RequestParam String fromDate,@RequestParam String toDate, Principal p, RedirectAttributes ra) {
        try {
            LocalDate from=LocalDate.parse(fromDate), to=LocalDate.parse(toDate);
            if(to.isBefore(from)||to.isAfter(from.plusDays(90))) throw new IllegalArgumentException("Choose a date range of up to 90 days.");
            int created=0;
            for(CoachingBatch batch:batches.findAllByOrderByCreatedAtDesc()) {
                if(!"ACTIVE".equals(batch.getStatus())) continue;
                for(BatchTimetable t:timetables.findByBatchId(batch.getId())) {
                    if(!"ACTIVE".equals(t.getStatus())) continue;
                    LocalDate start=LocalDate.parse(t.getEffectiveFrom());
                    LocalDate end=StringUtils.hasText(t.getEffectiveTo())?LocalDate.parse(t.getEffectiveTo()):LocalDate.MAX;
                    LocalDate cursor=from.isAfter(start)?from:start;
                    LocalDate limit=to.isBefore(end)?to:end;
                    for(LocalDate d=cursor;!d.isAfter(limit);d=d.plusDays(1)) {
                        if(t.getDays()==null||!t.getDays().contains(d.getDayOfWeek().name())) continue;
                        String sessionDate=d.toString();
                        boolean exists=sessions.findByBatchIdOrderBySessionDateAscStartTimeAsc(batch.getId()).stream()
                            .anyMatch(s->s.getSessionDate().equals(sessionDate)&&s.getTimetableId().equals(t.getId()));
                        if(exists) continue;
                        BatchClassSession s=new BatchClassSession(); s.setBatchId(batch.getId()); s.setBatchName(batch.getName());
                        s.setTimetableId(t.getId()); s.setSessionDate(d.toString()); s.setDayOfWeek(d.getDayOfWeek().name());
                        s.setStartTime(t.getStartTime()); s.setEndTime(t.getEndTime()); s.setMode(t.getMode());
                        s.setMeetingUrl(t.getMeetingUrl()); s.setRoom(t.getRoom()); sessions.save(s); created++;
                        notifications.notifyUser(batch.getTeacherUserId(),"Upcoming class scheduled",
                            batch.getName()+" is scheduled for "+sessionDate+" from "+t.getStartTime()+" to "+t.getEndTime()+".",
                            "BATCH_SESSION",s.getId());
                        for(BatchEnrollment e:enrollments.findByBatchId(batch.getId())) {
                            if(!"ENROLLED".equals(e.getStatus())) continue;
                            BatchAttendance a=new BatchAttendance(); a.setSessionId(s.getId()); a.setBatchId(batch.getId());
                            a.setStudentProfileId(e.getStudentProfileId()); a.setStudentName(e.getStudentName());
                            a.setGuardianUserId(e.getGuardianUserId()); attendance.save(a);
                            notifications.notifyUser(e.getGuardianUserId(),"Upcoming class scheduled",batch.getName()+" is scheduled for "+sessionDate+" from "+t.getStartTime()+" to "+t.getEndTime()+".","BATCH_SESSION",s.getId());
                        }
                    }
                }
            }
            audit.record(p.getName(),"BATCH_SESSIONS_GENERATED","BATCH_CLASS_SESSION",null,"Generated "+created+" class sessions from recurring timetables.");
            ra.addFlashAttribute("successMessage",created+" class sessions generated. Existing sessions were not duplicated.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/attendance";
    }

    @PostMapping("/sessions/{sessionId}/attendance/{attendanceId}")
    public String updateAttendance(@PathVariable String sessionId,@PathVariable String attendanceId,
            @RequestParam String status,@RequestParam(required=false) String remarks,Principal p,RedirectAttributes ra) {
        try {
            if(!List.of("PRESENT","ABSENT","LATE","EXCUSED").contains(status)) throw new IllegalArgumentException("Choose a valid attendance status.");
            BatchAttendance a=attendance.findById(attendanceId).orElseThrow(()->new IllegalArgumentException("Attendance record not found."));
            if(!sessionId.equals(a.getSessionId())) throw new IllegalArgumentException("Attendance record does not belong to this class session.");
            a.setStatus(status); a.setRemarks(remarks==null?"":remarks.trim()); a.setMarkedBy(p.getName()); a.setMarkedAt(Instant.now()); attendance.save(a);
            if("ABSENT".equals(status)) notifications.notifyUser(a.getGuardianUserId(),"Student absent from class",
                a.getStudentName()+" was marked absent for "+sessions.findById(sessionId).map(BatchClassSession::getBatchName).orElse("a scheduled class")+".",
                "BATCH_ATTENDANCE",sessionId);
            audit.record(p.getName(),"BATCH_ATTENDANCE_UPDATED","BATCH_ATTENDANCE",a.getId(),"Attendance marked "+status+" for "+a.getStudentName());
            ra.addFlashAttribute("successMessage","Attendance updated.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/attendance";
    }
}\n