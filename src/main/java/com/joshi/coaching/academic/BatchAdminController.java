package com.joshi.coaching.academic;

import com.joshi.coaching.service.AdminAuditService;
import com.joshi.coaching.tutor.*;
import java.security.Principal;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/batches")
public class BatchAdminController {
    private final CoachingBatchRepository batches;
    private final BatchEnrollmentRepository enrollments;
    private final BatchTimetableRepository timetables;
    private final BatchClassSessionRepository classSessions;
    private final BatchAttendanceRepository attendance;
    private final AcademicYearRepository years;
    private final AcademicClassRepository classes;
    private final AcademicSubjectRepository subjects;
    private final TutorProfileRepository teachers;
    private final TutorStudentProfileRepository students;
    private final AdminAuditService audit;

    public BatchAdminController(CoachingBatchRepository batches, BatchEnrollmentRepository enrollments,
            BatchTimetableRepository timetables, BatchClassSessionRepository classSessions,
            BatchAttendanceRepository attendance, AcademicYearRepository years, AcademicClassRepository classes,
            AcademicSubjectRepository subjects, TutorProfileRepository teachers,
            TutorStudentProfileRepository students, AdminAuditService audit) {
        this.batches=batches; this.enrollments=enrollments; this.timetables=timetables;
        this.classSessions=classSessions; this.attendance=attendance; this.years=years;
        this.classes=classes; this.subjects=subjects; this.teachers=teachers; this.students=students; this.audit=audit;
    }

    @GetMapping
    public String index(Model m) {
        List<CoachingBatch> all=batches.findAllByOrderByCreatedAtDesc();
        Map<String,Long> counts=new HashMap<>();
        for(CoachingBatch b:all) counts.put(b.getId(),enrollments.findByBatchId(b.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).count());
        m.addAttribute("batches",all); m.addAttribute("enrollmentCounts",counts);
        m.addAttribute("years",years.findAllByOrderByCreatedAtDesc());
        m.addAttribute("classes",classes.findAllByOrderByCreatedAtDesc());
        m.addAttribute("subjects",subjects.findAllByOrderByCreatedAtDesc());
        m.addAttribute("teachers",teachers.findTop300ByOrderByUpdatedAtDesc().stream().filter(t->"APPROVED".equalsIgnoreCase(t.getApplicationStatus())).toList());
        m.addAttribute("students",students.findAllByOrderByCreatedAtDesc().stream().filter(TutorStudentProfile::isGuardianConsent).toList());
        m.addAttribute("timetables",timetables.findAllByOrderByCreatedAtDesc());
        m.addAttribute("pageTitle","Batch and timetable management");
        return "admin/batches";
    }

    @PostMapping
    public String create(@RequestParam String name,@RequestParam String academicYearId,
            @RequestParam String classId,@RequestParam String subjectId,@RequestParam String teacherProfileId,
            @RequestParam(defaultValue="ONLINE") String mode,@RequestParam(required=false) String location,
            @RequestParam(defaultValue="30") int capacity,Principal p,RedirectAttributes ra) {
        try {
            require(name,"Batch name",100);
            if(capacity<1||capacity>500) throw new IllegalArgumentException("Batch capacity must be between 1 and 500.");
            AcademicYear year=years.findById(academicYearId).orElseThrow(()->new IllegalArgumentException("Select a valid academic year."));
            AcademicClass clazz=classes.findById(classId).orElseThrow(()->new IllegalArgumentException("Select a valid class."));
            AcademicSubject subject=subjects.findById(subjectId).orElseThrow(()->new IllegalArgumentException("Select a valid subject."));
            if(!clazz.isActive()||!subject.isActive()||!Objects.equals(subject.getClassId(),clazz.getId())) throw new IllegalArgumentException("The selected subject is not active under this class.");
            TutorProfile teacher=teachers.findById(teacherProfileId).orElseThrow(()->new IllegalArgumentException("Select a valid teacher."));
            if(!"APPROVED".equalsIgnoreCase(teacher.getApplicationStatus())) throw new IllegalArgumentException("Only an Admin-approved teacher can be assigned to a batch.");
            if(!List.of("ONLINE","OFFLINE","HYBRID").contains(mode)) throw new IllegalArgumentException("Choose a valid batch mode.");
            if(!"ONLINE".equals(mode)&&!StringUtils.hasText(location)) throw new IllegalArgumentException("Provide the classroom location for offline or hybrid batches.");
            CoachingBatch b=new CoachingBatch(); b.setName(name.trim()); b.setAcademicYearId(year.getId()); b.setAcademicYearName(year.getName());
            b.setClassId(clazz.getId()); b.setClassName(clazz.getDisplayName()); b.setSubjectId(subject.getId()); b.setSubjectName(subject.getName());
            b.setTeacherProfileId(teacher.getId()); b.setTeacherUserId(teacher.getUserId()); b.setTeacherName(teacher.getFullName());
            b.setMode(mode); b.setLocation(location==null?"":location.trim()); b.setCapacity(capacity);
            batches.save(b); audit.record(p.getName(),"BATCH_CREATED","COACHING_BATCH",b.getId(),"Created batch "+b.getName());
            ra.addFlashAttribute("successMessage","Batch created and teacher assigned.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/batches";
    }

    @PostMapping("/{id}/enrol")
    public String enrol(@PathVariable String id,@RequestParam String studentProfileId,Principal p,RedirectAttributes ra) {
        try {
            CoachingBatch batch=batches.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found."));
            if(!"ACTIVE".equals(batch.getStatus())) throw new IllegalArgumentException("Only active batches accept enrolments.");
            TutorStudentProfile student=students.findById(studentProfileId).orElseThrow(()->new IllegalArgumentException("Learner not found."));
            if(!student.isGuardianConsent()) throw new IllegalArgumentException("Guardian consent is required before batch enrolment.");
            if(enrollments.findByBatchId(id).stream().anyMatch(e->e.getStudentProfileId().equals(studentProfileId)&&"ENROLLED".equals(e.getStatus())))
                throw new IllegalArgumentException("This learner is already enrolled in the batch.");
            List<BatchEnrollment> current=enrollments.findByBatchId(id).stream().filter(e->"ENROLLED".equals(e.getStatus())).toList();
            if(current.size()>=batch.getCapacity()) throw new IllegalArgumentException("Batch capacity is full.");
            if(hasStudentScheduleConflict(studentProfileId,id)) throw new IllegalArgumentException("This learner already has another active batch at an overlapping weekly time.");
            BatchEnrollment e=new BatchEnrollment(); e.setBatchId(id); e.setStudentProfileId(student.getId());
            e.setStudentName(student.getStudentDisplayName()); e.setGuardianUserId(student.getGuardianUserId()); enrollments.save(e);
            for(BatchClassSession session:classSessions.findByBatchIdOrderBySessionDateAscStartTimeAsc(id)) {
                if(session.getSessionDate()!=null&&!LocalDate.parse(session.getSessionDate()).isBefore(LocalDate.now())
                        &&attendance.findBySessionId(session.getId()).stream().noneMatch(a->student.getId().equals(a.getStudentProfileId()))) {
                    BatchAttendance a=new BatchAttendance(); a.setSessionId(session.getId()); a.setBatchId(id);
                    a.setStudentProfileId(student.getId()); a.setStudentName(student.getStudentDisplayName());
                    a.setGuardianUserId(student.getGuardianUserId()); attendance.save(a);
                }
            }
            audit.record(p.getName(),"BATCH_STUDENT_ENROLLED","BATCH_ENROLLMENT",e.getId(),"Enrolled learner "+e.getStudentName()+" in "+batch.getName());
            ra.addFlashAttribute("successMessage","Learner enrolled successfully.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/batches";
    }

    @PostMapping("/{id}/timetable")
    public String timetable(@PathVariable String id,@RequestParam List<String> days,@RequestParam String startTime,
            @RequestParam String endTime,@RequestParam String effectiveFrom,@RequestParam(required=false) String effectiveTo,
            @RequestParam(defaultValue="ONLINE") String mode,@RequestParam(required=false) String meetingUrl,
            @RequestParam(required=false) String room,Principal p,RedirectAttributes ra) {
        try {
            CoachingBatch batch=batches.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found."));
            LocalTime start=LocalTime.parse(startTime),end=LocalTime.parse(endTime);
            LocalDate from=LocalDate.parse(effectiveFrom),to=StringUtils.hasText(effectiveTo)?LocalDate.parse(effectiveTo):null;
            if(!end.isAfter(start)) throw new IllegalArgumentException("End time must be later than start time.");
            if(to!=null&&to.isBefore(from)) throw new IllegalArgumentException("Timetable end date must not be before its start date.");
            if(days==null||days.isEmpty()||days.stream().anyMatch(d->!List.of("MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY").contains(d)))
                throw new IllegalArgumentException("Select at least one valid teaching day.");
            if(!List.of("ONLINE","OFFLINE","HYBRID").contains(mode)) throw new IllegalArgumentException("Choose a valid timetable mode.");
            if("ONLINE".equals(mode)&&!StringUtils.hasText(meetingUrl)) throw new IllegalArgumentException("Provide the online meeting link.");
            if(!"ONLINE".equals(mode)&&!StringUtils.hasText(room)) throw new IllegalArgumentException("Provide the classroom or venue.");
            BatchTimetable proposed=new BatchTimetable(); proposed.setBatchId(id); proposed.setBatchName(batch.getName());
            proposed.setDays(new ArrayList<>(new LinkedHashSet<>(days))); proposed.setStartTime(start.toString()); proposed.setEndTime(end.toString());
            proposed.setEffectiveFrom(from.toString()); proposed.setEffectiveTo(to==null?"":to.toString());
            proposed.setMode(mode); proposed.setMeetingUrl(meetingUrl==null?"":meetingUrl.trim()); proposed.setRoom(room==null?"":room.trim());
            if(hasTimetableConflict(batch,proposed,null)) throw new IllegalArgumentException("Timetable conflict: the teacher or an enrolled learner has another class at this time.");
            timetables.save(proposed); audit.record(p.getName(),"BATCH_TIMETABLE_CREATED","BATCH_TIMETABLE",proposed.getId(),"Created timetable for "+batch.getName());
            ra.addFlashAttribute("successMessage","Recurring timetable saved. Schedule conflicts were checked.");
        } catch(DateTimeParseException ex){ra.addFlashAttribute("errorMessage","Enter valid dates and times.");}
          catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/batches";
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable String id,@RequestParam String status,Principal p,RedirectAttributes ra) {
        try {
            if(!List.of("ACTIVE","PAUSED","COMPLETED").contains(status)) throw new IllegalArgumentException("Invalid batch status.");
            CoachingBatch b=batches.findById(id).orElseThrow(); b.setStatus(status); b.setUpdatedAt(Instant.now()); batches.save(b);
            audit.record(p.getName(),"BATCH_STATUS_"+status,"COACHING_BATCH",id,"Batch status changed to "+status);
            ra.addFlashAttribute("successMessage","Batch status updated.");
        } catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
        return "redirect:/admin/batches";
    }

    private boolean hasStudentScheduleConflict(String studentId,String targetBatchId) {
        Set<String> batchIds=new HashSet<>();
        for(BatchEnrollment e:enrollments.findAll()) if(studentId.equals(e.getStudentProfileId())&&"ENROLLED".equals(e.getStatus())&&!targetBatchId.equals(e.getBatchId())) batchIds.add(e.getBatchId());
        CoachingBatch target=batches.findById(targetBatchId).orElseThrow();
        for(BatchTimetable candidate:timetables.findByBatchId(targetBatchId)) {
            if(!"ACTIVE".equals(candidate.getStatus())) continue;
            for(String otherId:batchIds) for(BatchTimetable other:timetables.findByBatchId(otherId))
                if("ACTIVE".equals(other.getStatus())&&overlaps(candidate,other)) return true;
        }
        return false;
    }

    private boolean hasTimetableConflict(CoachingBatch batch,BatchTimetable proposed,String ignoredId) {
        Set<String> enrolled=new HashSet<>();
        for(BatchEnrollment e:enrollments.findByBatchId(batch.getId())) if("ENROLLED".equals(e.getStatus())) enrolled.add(e.getStudentProfileId());
        for(BatchTimetable existing:timetables.findAll()) {
            if(!"ACTIVE".equals(existing.getStatus())||existing.getId().equals(ignoredId)) continue;
            CoachingBatch other=batches.findById(existing.getBatchId()).orElse(null); if(other==null) continue;
            boolean sameTeacher=Objects.equals(batch.getTeacherUserId(),other.getTeacherUserId());
            boolean sharedStudent=!Collections.disjoint(enrolled,enrolledStudentIds(existing.getBatchId()));
            if((sameTeacher||sharedStudent)&&overlaps(proposed,existing)) return true;
        }
        return false;
    }

    private Set<String> enrolledStudentIds(String batchId) {
        Set<String> ids=new HashSet<>(); for(BatchEnrollment e:enrollments.findByBatchId(batchId)) if("ENROLLED".equals(e.getStatus())) ids.add(e.getStudentProfileId()); return ids;
    }
    private boolean overlaps(BatchTimetable a,BatchTimetable b) {
        if(Collections.disjoint(a.getDays()==null?List.of():a.getDays(),b.getDays()==null?List.of():b.getDays())) return false;
        LocalDate aStart=LocalDate.parse(a.getEffectiveFrom()), bStart=LocalDate.parse(b.getEffectiveFrom());
        LocalDate aEnd=StringUtils.hasText(a.getEffectiveTo())?LocalDate.parse(a.getEffectiveTo()):LocalDate.MAX;
        LocalDate bEnd=StringUtils.hasText(b.getEffectiveTo())?LocalDate.parse(b.getEffectiveTo()):LocalDate.MAX;
        if(aStart.isAfter(bEnd)||bStart.isAfter(aEnd)) return false;
        LocalTime as=LocalTime.parse(a.getStartTime()),ae=LocalTime.parse(a.getEndTime());
        LocalTime bs=LocalTime.parse(b.getStartTime()),be=LocalTime.parse(b.getEndTime());
        return as.isBefore(be)&&bs.isBefore(ae);
    }
    private void require(String value,String label,int max){if(!StringUtils.hasText(value)||value.trim().length()>max)throw new IllegalArgumentException(label+" is required and must be at most "+max+" characters.");}
}
