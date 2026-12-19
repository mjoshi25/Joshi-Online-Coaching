package com.joshi.coaching.tutor;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface CoachingSupportTicketRepository extends MongoRepository<CoachingSupportTicket,String> {
 List<CoachingSupportTicket> findByRequesterUserIdOrderByUpdatedAtDesc(String id);
 List<CoachingSupportTicket> findTop500ByOrderByUpdatedAtDesc();
}
