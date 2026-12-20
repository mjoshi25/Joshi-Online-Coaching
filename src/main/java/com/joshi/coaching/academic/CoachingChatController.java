package com.joshi.coaching.academic;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.notification.NotificationService;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tutor-connect/chat")
public class CoachingChatController {
 private final UserAccountRepository users; private final CoachingBatchRepository batches;
 private final BatchEnrollmentRepository enrollments; private final CoachingChatMessageRepository messages;
 private final NotificationService notifications;
 public CoachingChatController(UserAccountRepository users,CoachingBatchRepository batches,BatchEnrollmentRepository enrollments,CoachingChatMessageRepository messages,NotificationService notifications){this.users=users;this.batches=batches;this.enrollments=enrollments;this.messages=messages;this.notifications=notifications;}
 private UserAccount account(Principal p){UserAccount u=users.findByEmailIgnoreCase(p.getName()).orElseThrow(()->new IllegalStateException("Account not found."));if(u.getRole()!=Role.ROLE_CUSTOMER)throw new IllegalStateException("Use a parent or approved teacher account.");return u;}
 private boolean teacher(UserAccount u){return u.isTeacherAccessEnabled();}
 private CoachingBatch allowedBatch(String id,UserAccount u){CoachingBatch b=batches.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found."));if(teacher(u)&&u.getId().equals(b.getTeacherUserId()))return b;boolean enrolled=enrollments.findByBatchId(id).stream().anyMatch(e->u.getId().equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus()));if(!enrolled)throw new IllegalStateException("Chat is available only to the assigned teacher and enrolled families.");return b;}
 @GetMapping public String inbox(@RequestParam(required=false) String batchId,@RequestParam(defaultValue="GROUP") String scope,@RequestParam(required=false) String recipientUserId,Principal p,Model m){UserAccount u=account(p);List<CoachingBatch> available;if(teacher(u))available=batches.findAllByOrderByCreatedAtDesc().stream().filter(b->u.getId().equals(b.getTeacherUserId())&&"ACTIVE".equals(b.getStatus())).toList();else{Set<String> ids=new HashSet<>();enrollments.findByGuardianUserId(u.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).forEach(e->ids.add(e.getBatchId()));available=batches.findAllByOrderByCreatedAtDesc().stream().filter(b->ids.contains(b.getId())&&"ACTIVE".equals(b.getStatus())).toList();}
 if(batchId==null&&!available.isEmpty())batchId=available.get(0).getId();CoachingBatch selected=null;List<CoachingChatMessage> thread=List.of();if(batchId!=null){selected=allowedBatch(batchId,u);if(!List.of("GROUP","DIRECT").contains(scope))scope="GROUP";if("DIRECT".equals(scope)){if(teacher(u)){if(StringUtils.hasText(recipientUserId)&&enrollments.findByBatchId(batchId).stream().anyMatch(e->recipientUserId.equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus())))thread=messages.findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(batchId,scope,recipientUserId);}else thread=messages.findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(batchId,scope,u.getId());}else thread=messages.findTop300ByBatchIdAndScopeOrderBySentAtAsc(batchId,scope);}
 m.addAttribute("batches",available);m.addAttribute("selectedBatch",selected);m.addAttribute("recipients",selected==null||!teacher(u)?List.of():enrollments.findByBatchId(selected.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).toList());m.addAttribute("recipientUserId",recipientUserId);m.addAttribute("scope",scope);m.addAttribute("messages",thread);m.addAttribute("isTeacher",teacher(u));m.addAttribute("pageTitle","Teacher & student chat");return "tutor/coaching-chat";}
 @PostMapping("/send") public String send(@RequestParam String batchId,@RequestParam(defaultValue="GROUP") String scope,@RequestParam(required=false) String recipientUserId,@RequestParam String body,Principal p,RedirectAttributes ra){try{UserAccount u=account(p);CoachingBatch b=allowedBatch(batchId,u);if(!List.of("GROUP","DIRECT").contains(scope))throw new IllegalArgumentException("Choose a valid chat type.");if(!StringUtils.hasText(body)||body.trim().length()>2000)throw new IllegalArgumentException("Message must contain 1–2,000 characters.");String guardian=null;if("DIRECT".equals(scope)){if(teacher(u)){if(!StringUtils.hasText(recipientUserId)||enrollments.findByBatchId(batchId).stream().noneMatch(e->recipientUserId.equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus())))throw new IllegalArgumentException("Choose a currently enrolled family.");guardian=recipientUserId;}else guardian=u.getId();}
 CoachingChatMessage msg=new CoachingChatMessage();msg.setBatchId(batchId);msg.setScope(scope);msg.setGuardianUserId(guardian);msg.setSenderUserId(u.getId());msg.setSenderName(u.getFullName());msg.setSenderRole(teacher(u)?"TEACHER":"PARENT/GUARDIAN");msg.setBody(body.trim());messages.save(msg);
 if("GROUP".equals(scope)){if(teacher(u)){for(BatchEnrollment e:enrollments.findByBatchId(batchId))if("ENROLLED".equals(e.getStatus()))notifications.notifyUser(e.getGuardianUserId(),"New class group message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}else notifications.notifyUser(b.getTeacherUserId(),"New class group message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}else{String recipient=teacher(u)?guardian:b.getTeacherUserId();notifications.notifyUser(recipient,"New private class message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}ra.addFlashAttribute("successMessage","Message sent.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/chat?batchId="+batchId+"&scope="+scope+(recipientUserId==null?"":"&recipientUserId="+recipientUserId);}
}
