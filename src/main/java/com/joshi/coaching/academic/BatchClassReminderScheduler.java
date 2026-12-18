package com.joshi.coaching.academic;

import com.joshi.coaching.notification.NotificationService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BatchClassReminderScheduler {
    private final BatchClassSessionRepository sessions;
    private final BatchEnrollmentRepository enrollments;
    private final CoachingBatchRepository batches;
    private final NotificationService notifications;

    public BatchClassReminderScheduler(BatchClassSessionRepository sessions,
            BatchEnrollmentRepository enrollments, CoachingBatchRepository batches, NotificationService notifications) {
        this.sessions=sessions; this.enrollments=enrollments; this.batches=batches; this.notifications=notifications;
    }

    @Scheduled(cron="0 0 7 * * *", zone="Asia/Kolkata")
    public void sendTodayClassReminders() {
        String today=LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")).toString();
        List<BatchClassSession> todays=sessions.findBySessionDateBetweenOrderBySessionDateAscStartTimeAsc(today,today);
        for(BatchClassSession session:todays) {
            if(session.isReminderSent()||!"SCHEDULED".equals(session.getStatus())) continue;
            batches.findById(session.getBatchId()).ifPresent(batch -> notifications.notifyUser(batch.getTeacherUserId(),
                "Class reminder today",session.getBatchName()+" starts at "+session.getStartTime()+" today ("+today+").",
                "BATCH_SESSION",session.getId()));
            for(BatchEnrollment enrollment:enrollments.findByBatchId(session.getBatchId())) {
                if("ENROLLED".equals(enrollment.getStatus())) notifications.notifyUser(enrollment.getGuardianUserId(),
                    "Class reminder today",session.getBatchName()+" starts at "+session.getStartTime()+" today ("+today+").",
                    "BATCH_SESSION",session.getId());
            }
            session.setReminderSent(true); sessions.save(session);
        }
    }
}
