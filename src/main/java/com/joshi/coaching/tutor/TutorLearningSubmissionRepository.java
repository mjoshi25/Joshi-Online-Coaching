package com.joshi.coaching.tutor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorLearningSubmissionRepository extends MongoRepository<TutorLearningSubmission,String> { List<TutorLearningSubmission> findByAgreementIdOrderBySubmittedAtDesc(String agreementId); Optional<TutorLearningSubmission> findByTaskIdAndStudentProfileId(String taskId,String studentProfileId); }
