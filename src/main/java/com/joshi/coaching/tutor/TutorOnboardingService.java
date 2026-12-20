package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TutorOnboardingService {
 private final TutorProfileRepository profiles; private final TutorConnectSettingsService settings; private final com.joshi.coaching.notification.NotificationService notifications;
 public TutorOnboardingService(TutorProfileRepository profiles,TutorConnectSettingsService settings,com.joshi.coaching.notification.NotificationService notifications){this.profiles=profiles;this.settings=settings;this.notifications=notifications;}
 public TutorProfile getOrCreate(UserAccount user){return profiles.findByUserId(user.getId()).orElseGet(()->{TutorProfile p=new TutorProfile();p.setUserId(user.getId());p.setEmail(user.getEmail());p.setFullName(user.getFullName());p.setMobile(user.getMobile());p.setRegistrationFeePaise(settings.get().getTeacherRegistrationFeePaise());p.setRegistrationFeeStatus(p.getRegistrationFeePaise()>0?"PAYMENT_REQUIRED":"NOT_REQUIRED");return profiles.save(p);});}
 public TutorProfile saveApplication(UserAccount user,TutorProfile form){
  TutorConnectSettings cfg=settings.get();
  if(!cfg.isEnabled())throw new IllegalStateException("Tutor Connect applications are temporarily closed.");
  TutorProfile existing=profiles.findByUserId(user.getId()).orElse(null);
  boolean catalogueAlreadyAdministered=existing!=null&&"APPROVED".equals(existing.getApplicationStatus());
  boolean missingCatalogue=!catalogueAlreadyAdministered&&((form.getSubjects()==null||form.getSubjects().isEmpty())||(form.getGrades()==null||form.getGrades().isEmpty()));
  if(!StringUtils.hasText(form.getFullName())||!StringUtils.hasText(form.getMobile())||!StringUtils.hasText(form.getBio())||!StringUtils.hasText(form.getHighestQualification())||missingCatalogue||form.getTeachingModes()==null||form.getTeachingModes().isEmpty()||!StringUtils.hasText(form.getCity())||!StringUtils.hasText(form.getState())||!StringUtils.hasText(form.getPinCode()))
   throw new IllegalArgumentException("Complete all required profile, teaching mode and location fields.");
  if(!form.getPinCode().matches("[0-9]{6}"))throw new IllegalArgumentException("Enter a valid 6-digit PIN code.");
  TutorProfile p=getOrCreate(user);
  p.setFullName(form.getFullName().trim());p.setMobile(form.getMobile().trim());p.setDateOfBirth(form.getDateOfBirth());p.setGender(form.getGender());p.setBio(form.getBio().trim());p.setHighestQualification(form.getHighestQualification().trim());p.setTeachingExperience(form.getTeachingExperience());
  // Once a teacher is approved, catalogue classes/subjects are controlled by the
  // admin approval workflow. Profile edits must never overwrite those approvals.
  if(!catalogueAlreadyAdministered){p.setSubjects(form.getSubjects());p.setGrades(form.getGrades());}
  p.setTeachingModes(form.getTeachingModes());p.setLanguages(form.getLanguages());p.setAddressLine(form.getAddressLine());p.setCity(form.getCity().trim());p.setState(form.getState().trim());p.setPinCode(form.getPinCode());
  boolean feeOk=p.getRegistrationFeePaise()==0||"PAID".equals(p.getRegistrationFeeStatus());
  boolean docsOk=StringUtils.hasText(p.getIdentityDocumentUrl())&&(!cfg.isQualificationVerificationRequired()||StringUtils.hasText(p.getQualificationDocumentUrl()));
  if(!catalogueAlreadyAdministered)p.setApplicationStatus(feeOk&&docsOk?"SUBMITTED":"INCOMPLETE");
  p.setUpdatedAt(Instant.now());TutorProfile saved=profiles.save(p);
  if(!catalogueAlreadyAdministered&&"SUBMITTED".equals(saved.getApplicationStatus()))notifications.notifyAdmins("New tutor application",saved.getFullName()+" submitted a Tutor Connect application.","TUTOR_CONNECT",saved.getId());
  return saved;
 }

 public void attachIdentity(TutorProfile p,String url,String name){p.setIdentityDocumentUrl(url);p.setIdentityDocumentName(name);p.setIdentityVerificationStatus("PENDING");p.setUpdatedAt(Instant.now());profiles.save(p);}
 public void attachQualification(TutorProfile p,String url,String name){p.setQualificationDocumentUrl(url);p.setQualificationDocumentName(name);p.setQualificationVerificationStatus("PENDING");p.setUpdatedAt(Instant.now());profiles.save(p);}
 public void declareFee(TutorProfile p,String method,String reference,String proof){if(p.getRegistrationFeePaise()<=0)throw new IllegalStateException("No registration fee is due.");if(!StringUtils.hasText(method)||!java.util.List.of("UPI","BANK_TRANSFER","CASH").contains(method)||(!"CASH".equals(method)&&!StringUtils.hasText(reference)&&!StringUtils.hasText(proof)))throw new IllegalArgumentException("Choose a valid payment method and provide a reference or proof for digital payment.");p.setRegistrationPaymentMethod(method);p.setRegistrationPaymentReference(reference);p.setRegistrationPaymentProofUrl(proof);p.setRegistrationPaymentStatus("PENDING_ADMIN_VERIFICATION");p.setRegistrationFeeStatus("PAYMENT_UNDER_REVIEW");p.setUpdatedAt(Instant.now());profiles.save(p);}
 public void decide(TutorProfile p,String decision,String note,String admin){if(!"APPROVED".equals(decision)&&!"REJECTED".equals(decision)&&!"ACTION_REQUIRED".equals(decision))throw new IllegalArgumentException("Invalid review decision.");if("APPROVED".equals(decision)){if(p.getRegistrationFeePaise()>0&& !"PAID".equals(p.getRegistrationFeeStatus()))throw new IllegalStateException("Verify the registration fee before approving this tutor.");if(!StringUtils.hasText(p.getIdentityDocumentUrl()))throw new IllegalStateException("Upload an identity document before approval.");if(!"VERIFIED".equals(p.getIdentityVerificationStatus()))throw new IllegalStateException("Verify identity documents before approval.");if(settings.get().isQualificationVerificationRequired()&&!StringUtils.hasText(p.getQualificationDocumentUrl()))throw new IllegalStateException("Upload a qualification document before approval.");if(settings.get().isQualificationVerificationRequired()&& !"VERIFIED".equals(p.getQualificationVerificationStatus()))throw new IllegalStateException("Verify qualification documents before approval.");p.setRegistrationValidUntil(Instant.now().plus(settings.get().getRegistrationValidityDays(),ChronoUnit.DAYS));}p.setApplicationStatus(decision);p.setAdminNote(note);p.setReviewedBy(admin);p.setReviewedAt(Instant.now());p.setUpdatedAt(Instant.now());profiles.save(p);notifications.notifyUser(p.getUserId(),"Tutor application update","Your Tutor Connect application status is now "+decision+".","TUTOR_CONNECT",p.getId());}
 public void verifyFee(TutorProfile p,String admin){if(!"PENDING_ADMIN_VERIFICATION".equals(p.getRegistrationPaymentStatus()))throw new IllegalStateException("No registration payment is awaiting verification.");p.setRegistrationPaymentStatus("VERIFIED");p.setRegistrationFeeStatus("PAID");p.setReviewedBy(admin);p.setUpdatedAt(Instant.now());profiles.save(p);notifications.notifyUser(p.getUserId(),"Tutor registration fee verified","Your Tutor Connect registration payment has been verified.","TUTOR_CONNECT",p.getId());}
 public void verifyDocument(TutorProfile p,String type,String status,String admin){if(!java.util.List.of("VERIFIED","REJECTED").contains(status))throw new IllegalArgumentException("Invalid verification status.");if("IDENTITY".equals(type)){if(!StringUtils.hasText(p.getIdentityDocumentUrl()))throw new IllegalStateException("Identity document is missing. Ask the tutor to upload it first.");p.setIdentityVerificationStatus(status);}else if("QUALIFICATION".equals(type)){if(!StringUtils.hasText(p.getQualificationDocumentUrl()))throw new IllegalStateException("Qualification document is missing. Ask the tutor to upload it first.");p.setQualificationVerificationStatus(status);}else throw new IllegalArgumentException("Unknown document type.");p.setReviewedBy(admin);p.setUpdatedAt(Instant.now());profiles.save(p);}
}
