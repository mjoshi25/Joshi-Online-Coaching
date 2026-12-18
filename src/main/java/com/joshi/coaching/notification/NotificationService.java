package com.joshi.coaching.notification;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
 private final NotificationRepository notifications; private final UserAccountRepository users;
 public NotificationService(NotificationRepository notifications,UserAccountRepository users){this.notifications=notifications;this.users=users;}
 public void notifyUser(String userId,String title,String message,String targetType,String targetId){if(userId==null||userId.isBlank())return;CoachingNotification n=new CoachingNotification();n.setRecipientUserId(userId);n.setTitle(title);n.setMessage(message);n.setTargetType(targetType);n.setTargetId(targetId);n.setCreatedAt(Instant.now());notifications.save(n);}
 public void notifyAdmins(String title,String message,String targetType,String targetId){for(UserAccount u:users.findByRoleOrderByCreatedAtDesc(Role.ROLE_ADMIN))notifyUser(u.getId(),title,message,targetType,targetId);}
 public List<CoachingNotification> recent(String userId){return notifications.findTop100ByRecipientUserIdOrderByCreatedAtDesc(userId);}
 public long unread(String userId){return notifications.countByRecipientUserIdAndReadFalse(userId);}
 public CoachingNotification owned(String id,String userId){return notifications.findById(id).filter(n->userId.equals(n.getRecipientUserId())).orElseThrow();}
 public void markRead(CoachingNotification n){if(!n.isRead()){n.setRead(true);notifications.save(n);}}
 public void markAllRead(String userId){for(CoachingNotification n:notifications.findByRecipientUserIdAndReadFalse(userId)){n.setRead(true);notifications.save(n);}}
}
