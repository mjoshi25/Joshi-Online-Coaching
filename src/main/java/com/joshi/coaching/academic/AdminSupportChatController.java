package com.joshi.coaching.academic;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.CloudinaryImageService;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin-chat")
public class AdminSupportChatController {
 private final UserAccountRepository users; private final AdminSupportMessageRepository messages; private final NotificationService notifications; private final CloudinaryImageService uploads;
 public AdminSupportChatController(UserAccountRepository users,AdminSupportMessageRepository messages,NotificationService notifications,CloudinaryImageService uploads){this.users=users;this.messages=messages;this.notifications=notifications;this.uploads=uploads;}
 private UserAccount current(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow(()->new IllegalStateException("Account not found."));}
 @GetMapping public String inbox(@RequestParam(required=false) String userId,Principal p,Model model){
  UserAccount me=current(p); boolean admin=me.getRole()==Role.ROLE_ADMIN; UserAccount participant;
  if(admin){List<UserAccount> accounts=users.findByRoleOrderByCreatedAtDesc(Role.ROLE_CUSTOMER).stream().filter(UserAccount::isEnabled).toList();model.addAttribute("accounts",accounts);if(!StringUtils.hasText(userId)&&!accounts.isEmpty())userId=accounts.get(0).getId();if(!StringUtils.hasText(userId)){model.addAttribute("messages",List.of());model.addAttribute("pageTitle","Admin support chat");model.addAttribute("isAdmin",true);return "admin/support-chat";}participant=users.findById(userId).filter(a->a.getRole()==Role.ROLE_CUSTOMER).orElseThrow(()->new IllegalArgumentException("Select a valid teacher, student or parent account."));}
  else {participant=me;model.addAttribute("accounts",List.of());}
  model.addAttribute("participant",participant);model.addAttribute("selectedUserId",participant.getId());model.addAttribute("messages",messages.findTop300ByParticipantUserIdOrderBySentAtAsc(participant.getId()));model.addAttribute("isAdmin",admin);model.addAttribute("pageTitle","Admin support chat");return "admin/support-chat";
 }
 @PostMapping("/send") public String send(@RequestParam(required=false) String userId,@RequestParam(required=false) String body,@RequestParam(required=false) MultipartFile attachment,Principal p,RedirectAttributes ra){
  UserAccount me=current(p);boolean admin=me.getRole()==Role.ROLE_ADMIN;String participantId=admin?userId:me.getId();
  try{if(!StringUtils.hasText(participantId))throw new IllegalArgumentException("Select an account to contact.");UserAccount participant=users.findById(participantId).filter(a->a.getRole()==Role.ROLE_CUSTOMER&&a.isEnabled()).orElseThrow(()->new IllegalArgumentException("The selected account is unavailable."));if(!StringUtils.hasText(body)&&(attachment==null||attachment.isEmpty()))throw new IllegalArgumentException("Write a message or attach a file.");if(body!=null&&body.length()>3000)throw new IllegalArgumentException("Message must be 3,000 characters or fewer.");
   AdminSupportMessage msg=new AdminSupportMessage();msg.setParticipantUserId(participantId);msg.setSenderUserId(me.getId());msg.setSenderName(me.getFullName());msg.setSenderRole(admin?"ADMIN":(me.isTeacherAccessEnabled()?"TEACHER":"PARENT/STUDENT"));msg.setBody(body==null?"":body.trim());
   if(attachment!=null&&!attachment.isEmpty()){Map<String,Object> uploaded=uploads.uploadDocument(attachment,"admin-support-chat");msg.setAttachmentUrl(String.valueOf(uploaded.get("secure_url")));msg.setAttachmentName(attachment.getOriginalFilename());}
   messages.save(msg);if(admin)notifications.notifyUser(participantId,"New message from coaching admin",StringUtils.hasText(body)?body.trim():"The admin sent you an attachment.","ADMIN_CHAT",participantId);else notifications.notifyAdmins("New support chat message",me.getFullName()+" sent a message.","ADMIN_CHAT",participantId);ra.addFlashAttribute("successMessage","Message sent.");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/admin-chat"+(admin&&StringUtils.hasText(participantId)?"?userId="+participantId:"");
 }
}
