package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface MultiSubjectTuitionRequestRepository extends MongoRepository<MultiSubjectTuitionRequest,String> {
 List<MultiSubjectTuitionRequest> findByParentUserIdOrderByUpdatedAtDesc(String id);
 List<MultiSubjectTuitionRequest> findByTutorUserIdOrderByUpdatedAtDesc(String id);
 List<MultiSubjectTuitionRequest> findTop500ByOrderByUpdatedAtDesc();
}
