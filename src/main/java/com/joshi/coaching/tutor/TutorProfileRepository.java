package com.joshi.coaching.tutor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorProfileRepository extends MongoRepository<TutorProfile,String> {
 Optional<TutorProfile> findByUserId(String userId);
 List<TutorProfile> findTop300ByOrderByUpdatedAtDesc();
}
