package com.joshi.coaching.tutor;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface TutorIndependentWhiteboardRoomRepository extends MongoRepository<TutorIndependentWhiteboardRoom,String>{
 List<TutorIndependentWhiteboardRoom> findByTutorUserIdOrderByUpdatedAtDesc(String tutorUserId);
 Optional<TutorIndependentWhiteboardRoom> findByInviteCodeAndActiveTrue(String inviteCode);
 List<TutorIndependentWhiteboardRoom> findByParticipantUserIdsContainingAndActiveTrueOrderByUpdatedAtDesc(String userId);
}
