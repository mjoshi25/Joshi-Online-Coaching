package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorAvailabilityRepository extends MongoRepository<TutorAvailability,String> {
 List<TutorAvailability> findByTutorProfileIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(String tutorProfileId);
 List<TutorAvailability> findByTutorProfileIdOrderByDayOfWeekAscStartTimeAsc(String tutorProfileId);
}
