package com.joshi.coaching.academic;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AcademicChapterRepository extends MongoRepository<AcademicChapter, String> {
    List<AcademicChapter> findAllByOrderByCreatedAtDesc();
}
