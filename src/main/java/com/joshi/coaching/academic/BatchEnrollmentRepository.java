package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchEnrollmentRepository extends MongoRepository<BatchEnrollment, String> {
    List<BatchEnrollment> findAllByOrderByEnrolledAtDesc();
    List<BatchEnrollment> findByBatchId(String batchId);
    List<BatchEnrollment> findByGuardianUserId(String guardianUserId);
}
