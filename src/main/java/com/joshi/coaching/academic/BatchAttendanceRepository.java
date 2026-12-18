package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchAttendanceRepository extends MongoRepository<BatchAttendance, String> {
    List<BatchAttendance> findAllByOrderByMarkedAtDesc();
    List<BatchAttendance> findBySessionId(String sessionId);
    List<BatchAttendance> findByGuardianUserIdOrderByMarkedAtDesc(String guardianUserId);
    List<BatchAttendance> findByStudentProfileIdOrderByMarkedAtDesc(String studentProfileId);
}
