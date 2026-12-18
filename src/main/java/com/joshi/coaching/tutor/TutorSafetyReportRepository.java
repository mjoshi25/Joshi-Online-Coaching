package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorSafetyReportRepository extends MongoRepository<TutorSafetyReport,String> { List<TutorSafetyReport> findByReporterUserIdOrderByCreatedAtDesc(String reporterUserId); List<TutorSafetyReport> findAllByOrderByCreatedAtDesc(); }
