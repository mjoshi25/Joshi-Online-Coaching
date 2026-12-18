package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AcademicSubjectRepository extends MongoRepository<AcademicSubject, String> {
    List<AcademicSubject> findAllByOrderByCreatedAtDesc();
}
