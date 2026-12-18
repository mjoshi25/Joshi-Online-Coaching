package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BatchAssignmentSubmissionRepository extends MongoRepository<BatchAssignmentSubmission, String> {
    List<BatchAssignmentSubmission> findAllByOrderBySubmittedAtDesc();
    List<BatchAssignmentSubmission> findByAssignmentId(String assignmentId);
    java.util.Optional<BatchAssignmentSubmission> findByAssignmentIdAndStudentProfileId(String assignmentId, String studentProfileId);
    List<BatchAssignmentSubmission> findByGuardianUserIdOrderBySubmittedAtDesc(String guardianUserId);
    List<BatchAssignmentSubmission> findByStudentProfileIdOrderBySubmittedAtDesc(String studentProfileId);
}
