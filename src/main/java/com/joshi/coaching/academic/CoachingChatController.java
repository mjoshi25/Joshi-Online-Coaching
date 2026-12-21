package com.joshi.coaching.academic;

import com.joshi.coaching.model.Role;
import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.notification.NotificationService;
import com.joshi.coaching.tutor.MultiSubjectTuitionRequest;
import com.joshi.coaching.tutor.MultiSubjectTuitionRequestRepository;
import com.joshi.coaching.tutor.TutorEngagement;
import com.joshi.coaching.tutor.TutorEngagementRepository;
import com.joshi.coaching.tutor.TutorEngagementService;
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
 private final NotificationService notifications; private final MultiSubjectTuitionRequestRepository tuitionRequests; private final TutorEngagementRepository engagements; private final TutorEngagementService engagementService;
 public CoachingChatController(UserAccountRepository users,CoachingBatchRepository batches,BatchEnrollmentRepository enrollments,CoachingChatMessageRepository messages,NotificationService notifications,MultiSubjectTuitionRequestRepository tuitionRequests,TutorEngagementRepository engagements,TutorEngagementService engagementService){this.users=users;this.batches=batches;this.enrollments=enrollments;this.messages=messages;this.notifications=notifications;this.tuitionRequests=tuitionRequests;this.engagements=engagements;this.engagementService=engagementService;}
 private UserAccount account(Principal p){UserAccount u=users.findByEmailIgnoreCase(p.getName()).orElseThrow(()->new IllegalStateException("Account not found."));if(u.getRole()!=Role.ROLE_CUSTOMER)throw new IllegalStateException("Use a parent or approved teacher account.");return u;}
 private boolean teacher(UserAccount u){return u.isTeacherAccessEnabled();}
 private CoachingBatch allowedBatch(String id,UserAccount u){CoachingBatch b=batches.findById(id).orElseThrow(()->new IllegalArgumentException("Batch not found."));if(teacher(u)&&u.getId().equals(b.getTeacherUserId()))return b;boolean enrolled=enrollments.findByBatchId(id).stream().anyMatch(e->u.getId().equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus()));if(!enrolled)throw new IllegalStateException("Chat is available only to the assigned teacher and enrolled families.");return b;}
 private MultiSubjectTuitionRequest allowedRequest(String id,UserAccount u){MultiSubjectTuitionRequest r=tuitionRequests.findById(id).orElseThrow(()->new IllegalArgumentException("Tuition conversation not found."));if(!u.getId().equals(r.getParentUserId())&&!u.getId().equals(r.getTutorUserId()))throw new IllegalStateException("You cannot access this private conversation.");return r;}
 @GetMapping public String inbox(@RequestParam(required=false) String batchId,@RequestParam(defaultValue="GROUP") String scope,@RequestParam(required=false) String recipientUserId,@RequestParam(required=false) String requestId,@RequestParam(required=false) String enquiryId,Principal p,Model m){
  UserAccount u=account(p); boolean isTeacher=teacher(u);
  List<CoachingBatch> available;
  if(isTeacher) available=batches.findAllByOrderByCreatedAtDesc().stream().filter(b->u.getId().equals(b.getTeacherUserId())&&"ACTIVE".equals(b.getStatus())).toList();
  else {Set<String> ids=new HashSet<>();enrollments.findByGuardianUserId(u.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).forEach(e->ids.add(e.getBatchId()));available=batches.findAllByOrderByCreatedAtDesc().stream().filter(b->ids.contains(b.getId())&&"ACTIVE".equals(b.getStatus())).toList();}
  List<MultiSubjectTuitionRequest> conversations=isTeacher?tuitionRequests.findByTutorUserIdOrderByUpdatedAtDesc(u.getId()):tuitionRequests.findByParentUserIdOrderByUpdatedAtDesc(u.getId());
  List<TutorEngagement> enquiries=isTeacher?engagements.findByTutorUserIdOrderByUpdatedAtDesc(u.getId()):engagements.findByParentUserIdOrderByUpdatedAtDesc(u.getId());
  if(enquiryId==null&&requestId==null&&!enquiries.isEmpty()&&batchId==null)enquiryId=enquiries.get(0).getId();
  TutorEngagement selectedEnquiry=null;
  CoachingBatch selected=null; MultiSubjectTuitionRequest selectedRequest=null; List<CoachingChatMessage> thread=List.of();
  if(StringUtils.hasText(enquiryId)){selectedEnquiry=engagements.findById(enquiryId).orElseThrow(()->new IllegalArgumentException("Enquiry not found."));if(!u.getId().equals(selectedEnquiry.getParentUserId())&&!u.getId().equals(selectedEnquiry.getTutorUserId()))throw new IllegalStateException("You cannot access this private conversation.");scope="ENQUIRY";}
  else if(StringUtils.hasText(requestId)){selectedRequest=allowedRequest(requestId,u);String key="REQUEST:"+selectedRequest.getId();thread=messages.findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(key,"DIRECT",selectedRequest.getParentUserId());scope="REQUEST";}
  else {
   if(batchId==null&&!available.isEmpty())batchId=available.get(0).getId();
   if(StringUtils.hasText(batchId)){selected=allowedBatch(batchId,u);if(!List.of("GROUP","DIRECT").contains(scope))scope="GROUP";if("DIRECT".equals(scope)){if(isTeacher){if(StringUtils.hasText(recipientUserId)&&enrollments.findByBatchId(batchId).stream().anyMatch(e->recipientUserId.equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus())))thread=messages.findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(batchId,scope,recipientUserId);}else thread=messages.findTop300ByBatchIdAndScopeAndGuardianUserIdOrderBySentAtAsc(batchId,scope,u.getId());}else thread=messages.findTop300ByBatchIdAndScopeOrderBySentAtAsc(batchId,scope);}
  }
  m.addAttribute("batches",available);m.addAttribute("selectedBatch",selected);m.addAttribute("recipients",selected==null||!isTeacher?List.of():enrollments.findByBatchId(selected.getId()).stream().filter(e->"ENROLLED".equals(e.getStatus())).toList());m.addAttribute("recipientUserId",recipientUserId);m.addAttribute("scope",scope);m.addAttribute("messages",thread);m.addAttribute("isTeacher",isTeacher);m.addAttribute("conversations",conversations);m.addAttribute("selectedRequest",selectedRequest);m.addAttribute("enquiries",enquiries);m.addAttribute("selectedEnquiry",selectedEnquiry);m.addAttribute("pageTitle","Teacher & student chat");return "tutor/coaching-chat";
 }
 @PostMapping("/send") public String send(@RequestParam(required=false) String batchId,@RequestParam(defaultValue="GROUP") String scope,@RequestParam(required=false) String recipientUserId,@RequestParam(required=false) String requestId,@RequestParam(required=false) String enquiryId,@RequestParam String body,Principal p,RedirectAttributes ra){
  UserAccount u=account(p);String redirect;
  try{if(!StringUtils.hasText(body)||body.trim().length()>2000)throw new IllegalArgumentException("Message must contain 1–2,000 characters.");
   if(StringUtils.hasText(enquiryId)){TutorEngagement e=engagementService.findFor(u,enquiryId);engagementService.message(u,enquiryId,body.trim());ra.addFlashAttribute("successMessage","Private message sent.");redirect="redirect:/tutor-connect/chat?enquiryId="+enquiryId;
   }else if(StringUtils.hasText(requestId)){MultiSubjectTuitionRequest r=allowedRequest(requestId,u);CoachingChatMessage msg=new CoachingChatMessage();msg.setBatchId("REQUEST:"+r.getId());msg.setScope("DIRECT");msg.setGuardianUserId(r.getParentUserId());msg.setSenderUserId(u.getId());msg.setSenderName(u.getFullName());msg.setSenderRole(teacher(u)?"TEACHER":"PARENT/GUARDIAN");msg.setBody(body.trim());messages.save(msg);String recipient=teacher(u)?r.getParentUserId():r.getTutorUserId();notifications.notifyUser(recipient,"New private teacher message","New message about "+r.getStudentDisplayName()+"'s tuition request.","COACHING_CHAT",r.getId());ra.addFlashAttribute("successMessage","Private message sent.");redirect="redirect:/tutor-connect/chat?requestId="+requestId;
   }else{CoachingBatch b=allowedBatch(batchId,u);if(!List.of("GROUP","DIRECT").contains(scope))throw new IllegalArgumentException("Choose a valid chat type.");String guardian=null;if("DIRECT".equals(scope)){if(teacher(u)){if(!StringUtils.hasText(recipientUserId)||enrollments.findByBatchId(batchId).stream().noneMatch(e->recipientUserId.equals(e.getGuardianUserId())&&"ENROLLED".equals(e.getStatus())))throw new IllegalArgumentException("Choose a currently enrolled family.");guardian=recipientUserId;}else guardian=u.getId();}
    CoachingChatMessage msg=new CoachingChatMessage();msg.setBatchId(batchId);msg.setScope(scope);msg.setGuardianUserId(guardian);msg.setSenderUserId(u.getId());msg.setSenderName(u.getFullName());msg.setSenderRole(teacher(u)?"TEACHER":"PARENT/GUARDIAN");msg.setBody(body.trim());messages.save(msg);
    if("GROUP".equals(scope)){if(teacher(u)){for(BatchEnrollment e:enrollments.findByBatchId(batchId))if("ENROLLED".equals(e.getStatus()))notifications.notifyUser(e.getGuardianUserId(),"New class group message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}else notifications.notifyUser(b.getTeacherUserId(),"New class group message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}else{String recipient=teacher(u)?guardian:b.getTeacherUserId();notifications.notifyUser(recipient,"New private class message",b.getName()+": "+body.trim(),"COACHING_CHAT",batchId);}ra.addFlashAttribute("successMessage","Message sent.");redirect="redirect:/tutor-connect/chat?batchId="+batchId+"&scope="+scope+(recipientUserId==null?"":"&recipientUserId="+recipientUserId);}
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());redirect=StringUtils.hasText(enquiryId)?"redirect:/tutor-connect/chat?enquiryId="+enquiryId:(StringUtils.hasText(requestId)?"redirect:/tutor-connect/chat?requestId="+requestId:"redirect:/tutor-connect/chat");}return redirect;
 }
}
