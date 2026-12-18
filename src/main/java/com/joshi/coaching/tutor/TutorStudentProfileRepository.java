package com.joshi.coaching.tutor;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TutorStudentProfileRepository extends MongoRepository<TutorStudentProfile, String> {
    List<TutorStudentProfile> findByGuardianUserIdOrderByCreatedAtDesc(String guardianUserId);

    /** Admin-only list of learner profiles across all parent/guardian accounts. */
    List<TutorStudentProfile> findAllByOrderByCreatedAtDesc();
}
