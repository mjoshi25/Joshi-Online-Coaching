package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service public class TutorSafetyService {
 private final TutorSafetyReportRepository reports; private final TutorEngagementRepository engagements;
 public TutorSafetyService(TutorSafetyReportRepository r,TutorEngagementRepository e){reports=r;engagements=e;}
 public TutorSafetyReport submit(UserAccount actor,String agreementId,String category,String description,String severity){
  TutorEngagement a=engagements.findById(agreementId).orElseThrow(()->new IllegalArgumentException("Agreement not found."));
  if(!actor.getId().equals(a.getParentUserId())&&!actor.getId().equals(a.getTutorUserId())) throw new SecurityException("You are not a participant in this agreement.");
  if(a.getParentAcceptedAt()==null) throw new IllegalStateException("A report requires an accepted tuition agreement.");
  if(category==null||category.isBlank()||description==null||description.trim().length()<10||description.length()>5000) throw new IllegalArgumentException("Choose a category and provide a description of 10–5000 characters.");
  TutorSafetyReport r=new TutorSafetyReport();r.setAgreementId(agreementId);r.setReporterUserId(actor.getId());r.setReporterEmail(actor.getEmail());r.setCategory(category.trim());r.setDescription(description.trim());r.setSeverity("URGENT".equalsIgnoreCase(severity)?"URGENT":"STANDARD");return reports.save(r);
 }
 public List<TutorSafetyReport> mine(UserAccount actor){return reports.findByReporterUserIdOrderByCreatedAtDesc(actor.getId());}
 public List<TutorSafetyReport> all(){return reports.findAllByOrderByCreatedAtDesc();}
 public TutorSafetyReport update(String id,String status,String notes,String admin){TutorSafetyReport r=reports.findById(id).orElseThrow();if(!List.of("OPEN","UNDER_REVIEW","ACTION_REQUIRED","RESOLVED","CLOSED").contains(status))throw new IllegalArgumentException("Invalid report status.");r.setStatus(status);r.setAdminNotes(notes==null?"":notes.substring(0,Math.min(notes.length(),3000)));r.setAssignedAdmin(admin);r.setUpdatedAt(Instant.now());return reports.save(r);}
}
