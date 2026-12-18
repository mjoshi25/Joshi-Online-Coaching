package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AcademicClassRepository extends MongoRepository<AcademicClass, String> {
    List<AcademicClass> findAllByOrderByCreatedAtDesc();
}
