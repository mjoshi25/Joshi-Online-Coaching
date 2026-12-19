package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorOfferingRepository extends MongoRepository<TutorOffering,String> {
 List<TutorOffering> findByTutorProfileIdOrderByClassNameAscSubjectAsc(String tutorProfileId);
 List<TutorOffering> findByActiveTrueOrderByClassNameAscSubjectAsc();
}
