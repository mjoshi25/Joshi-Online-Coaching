package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorAttendanceRepository extends MongoRepository<TutorAttendance,String> { List<TutorAttendance> findByAgreementIdOrderByMarkedAtDesc(String agreementId); List<TutorAttendance> findBySessionId(String sessionId); }
