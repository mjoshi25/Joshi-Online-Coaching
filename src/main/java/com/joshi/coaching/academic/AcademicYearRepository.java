package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AcademicYearRepository extends MongoRepository<AcademicYear, String> {
    List<AcademicYear> findAllByOrderByCreatedAtDesc();
}
