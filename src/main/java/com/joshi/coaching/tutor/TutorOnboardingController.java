package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.CloudinaryImageService;
import java.security.Principal;
import java.util.Map;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.List;
import java.util.ArrayList;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorOnboardingController {
 private final com.joshi.coaching.service.AdminAuditService audit; private final UserAccountRepository users; private final TutorProfileRepository profiles; private final TutorOnboardingService service; private final TutorConnectSettingsService settings; private final CloudinaryImageService uploads;
 public TutorOnboardingController(UserAccountRepository users,TutorProfileRepository profiles,TutorOnboardingService service,TutorConnectSettingsService settings,CloudinaryImageService uploads,com.joshi.coaching.service.AdminAuditService audit){this.audit=audit;this.users=users;this.profiles=profiles;this.service=service;this.settings=settings;this.uploads=uploads;}
 private UserAccount user(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 @GetMapping("/tutor-connect/apply") public String form(Principal p,Model m){if(!settings.get().isEnabled()){m.addAttribute("closed",true);return "tutor/apply";}m.addAttribute("profile",service.getOrCreate(user(p)));m.addAttribute("settings",settings.get());return "tutor/apply";}
 @PostMapping("/tutor-connect/apply") public String submit(@ModelAttribute TutorProfile form,Principal p,RedirectAttributes ra){try{TutorProfile saved=service.saveApplication(user(p),form);ra.addFlashAttribute("successMessage",saved.getApplicationStatus().equals("SUBMITTED")?"Application submitted for Admin review.":"Profile saved. Complete the required document steps before review.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/apply";}
 @GetMapping("/admin/tutor-connect/catalogue")
 public String approvedCatalogue(Model model){
  model.addAttribute("profiles",profiles.findAll().stream()
   .filter(profile->(profile.getGrades()!=null&&!profile.getGrades().isEmpty())||(profile.getSubjectsByClass()!=null&&!profile.getSubjectsByClass().isEmpty()))
   .toList());
  return "admin/tutor-connect-approved-catalogue";
 }
 @GetMapping("/admin/tutor-connect/catalogue-requests")
 public String catalogueRequests(Model model){
  List<TutorProfile> pending=profiles.findTop300ByOrderByUpdatedAtDesc().stream()
   .filter(profile->(profile.getPendingGrades()!=null&&!profile.getPendingGrades().isEmpty())
    ||(profile.getPendingSubjects()!=null&&!profile.getPendingSubjects().isEmpty())
    ||(profile.getPendingSubjectsByClass()!=null&&!profile.getPendingSubjectsByClass().isEmpty()))
   .toList();
  model.addAttribute("profiles",pending);
  return "admin/tutor-connect-catalogue-requests";
 }
 @PostMapping("/tutor-connect/teaching/catalogue-request")
 public String requestCatalogueItem(@RequestParam String type,@RequestParam String value,@RequestParam(required=false) String className,Principal p,RedirectAttributes ra){
  try{
   TutorProfile profile=profiles.findByUserId(user(p).getId()).orElseThrow(()->new IllegalStateException("Complete your teacher profile first."));
   normalizeCatalogue(profile);
   if(!"APPROVED".equals(profile.getApplicationStatus())||profile.getRegistrationValidUntil()==null||!profile.getRegistrationValidUntil().isAfter(java.time.Instant.now()))
    throw new IllegalStateException("Your teacher profile must be approved and active before requesting catalogue changes.");
   String clean=value==null?"":value.trim().replaceAll("\\s+"," ");
   if(clean.length()<2||clean.length()>60||!clean.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} .&()/-]*"))
    throw new IllegalArgumentException("Enter a valid name (2–60 characters).");
   if("CLASS".equals(type)){
    if(profile.getGrades().stream().anyMatch(x->x.equalsIgnoreCase(clean))||profile.getPendingGrades().stream().anyMatch(x->x.equalsIgnoreCase(clean)))throw new IllegalArgumentException("This class is already approved or pending.");
    profile.getPendingGrades().add(clean);
   }else if("SUBJECT".equals(type)){
    String selectedClass=className==null?"":className.trim();
    if(!profile.getGrades().contains(selectedClass))throw new IllegalArgumentException("Select one of your approved classes before requesting a subject.");
    List<String> pending=profile.getPendingSubjectsByClass().computeIfAbsent(selectedClass,k->new ArrayList<>());
    List<String> approvedForClass=profile.getSubjectsByClass().getOrDefault(selectedClass,new ArrayList<>());
    if(approvedForClass.stream().anyMatch(x->x.equalsIgnoreCase(clean))||pending.stream().anyMatch(x->x.equalsIgnoreCase(clean)))throw new IllegalArgumentException("This subject is already approved or pending for the selected class.");
    pending.add(clean);
   }else throw new IllegalArgumentException("Choose class or subject.");
   profile.setUpdatedAt(java.time.Instant.now());profiles.save(profile);
   ra.addFlashAttribute("successMessage","Your "+("CLASS".equals(type)?"class":"subject for "+className)+" request was sent to Admin for approval.");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/tutor-connect/teaching/classes";
 }
 @PostMapping("/admin/tutor-connect/applications/{id}/catalogue-decision")
 public String catalogueDecision(@PathVariable String id,@RequestParam String type,@RequestParam String value,@RequestParam(required=false) String className,@RequestParam String decision,Principal p,RedirectAttributes ra){
  try{
   TutorProfile profile=profiles.findById(id).orElseThrow();
   normalizeCatalogue(profile);
   boolean approve="APPROVE".equals(decision);
   if(!approve&&!"REJECT".equals(decision))throw new IllegalArgumentException("Invalid decision.");
   if("CLASS".equals(type)){
    String pending=profile.getPendingGrades().stream().filter(x->x.equals(value)).findFirst().orElseThrow(()->new IllegalArgumentException("Pending class request not found."));
    profile.getPendingGrades().remove(pending);if(approve)profile.getGrades().add(pending);
   }else if("SUBJECT".equals(type)){
    if(className!=null&&!className.isBlank()){
     List<String> pending=profile.getPendingSubjectsByClass().getOrDefault(className,new ArrayList<>());
     String item=pending.stream().filter(x->x.equals(value)).findFirst().orElseThrow(()->new IllegalArgumentException("Pending subject request not found for this class."));
     pending.remove(item);if(pending.isEmpty())profile.getPendingSubjectsByClass().remove(className);
     if(approve){
      List<String> approved=profile.getSubjectsByClass().computeIfAbsent(className,k->new ArrayList<>());
      if(!approved.stream().anyMatch(x->x.equalsIgnoreCase(item)))approved.add(item);
      if(!profile.getSubjects().stream().anyMatch(x->x.equalsIgnoreCase(item)))profile.getSubjects().add(item);
     }
    }else{
     String pending=profile.getPendingSubjects().stream().filter(x->x.equals(value)).findFirst().orElseThrow(()->new IllegalArgumentException("Pending subject request not found."));
     profile.getPendingSubjects().remove(pending);if(approve)profile.getSubjects().add(pending);
    }
   }else throw new IllegalArgumentException("Invalid catalogue item type.");
   profile.setUpdatedAt(java.time.Instant.now());profiles.save(profile);
   audit.record(p.getName(),"TEACHER_CATALOGUE_"+decision,"TEACHER_PROFILE",id,type+": "+value);
   ra.addFlashAttribute("successMessage","Catalogue request "+decision.toLowerCase()+".");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/admin/tutor-connect/applications/"+id;
 }
 @PostMapping("/tutor-connect/document") public String document(@RequestParam String type,@RequestParam MultipartFile file,Principal p,RedirectAttributes ra){try{if(file==null||file.isEmpty()||file.getSize()>8*1024*1024)throw new IllegalArgumentException("Choose a document smaller than 8 MB.");String ct=file.getContentType();if(ct==null||!(ct.equals("application/pdf")||ct.startsWith("image/")))throw new IllegalArgumentException("Only PDF or image documents are accepted.");TutorProfile profile=service.getOrCreate(user(p));Map<String,Object> uploaded=uploads.uploadDocument(file,"joshi-online-coaching/tutor-documents");String url=String.valueOf(uploaded.get("secure_url"));if("IDENTITY".equals(type))service.attachIdentity(profile,url,file.getOriginalFilename());else if("QUALIFICATION".equals(type))service.attachQualification(profile,url,file.getOriginalFilename());else throw new IllegalArgumentException("Invalid document type.");ra.addFlashAttribute("successMessage","Document uploaded. Verification is pending.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/tutor-connect/apply";}

 @GetMapping("/tutor-connect/document/{type}")
 public ResponseEntity<byte[]> downloadOwnDocument(@PathVariable String type, Principal principal) {
  UserAccount current=user(principal);
  TutorProfile profile=profiles.findByUserId(current.getId()).orElseThrow();
  return documentResponse(profile,type);
 }

 @GetMapping("/admin/tutor-connect/applications/{id}/document/{type}")
 public ResponseEntity<byte[]> downloadApplicationDocument(@PathVariable String id,@PathVariable String type) {
  TutorProfile profile=profiles.findById(id).orElseThrow();
  return documentResponse(profile,type);
 }

 private ResponseEntity<byte[]> documentResponse(TutorProfile profile,String type) {
  boolean identity="IDENTITY".equalsIgnoreCase(type);
  boolean qualification="QUALIFICATION".equalsIgnoreCase(type);
  if(!identity&&!qualification) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
  String remoteUrl=identity?profile.getIdentityDocumentUrl():profile.getQualificationDocumentUrl();
  String originalName=identity?profile.getIdentityDocumentName():profile.getQualificationDocumentName();
  if(remoteUrl==null||remoteUrl.isBlank()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND,"Document not found.");
  HttpURLConnection connection=null;
  try {
   URI uri=URI.create(remoteUrl);
   String host=uri.getHost();
   if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||!host.equalsIgnoreCase("res.cloudinary.com"))
    throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,"Stored document URL is not trusted.");
   URL url=uri.toURL();
   connection=(HttpURLConnection)url.openConnection();
   connection.setConnectTimeout(10000);
   connection.setReadTimeout(20000);
   connection.setInstanceFollowRedirects(false);
   int status=connection.getResponseCode();
   if(status<200||status>=300) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,"Unable to retrieve the uploaded document.");
   int length=connection.getContentLength();
   if(length>8*1024*1024) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,"Uploaded document exceeds the allowed size.");
   byte[] bytes;
   try(InputStream in=connection.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()) {
    byte[] buffer=new byte[8192]; int count; int total=0;
    while((count=in.read(buffer))!=-1) { total+=count; if(total>8*1024*1024) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,"Uploaded document exceeds the allowed size."); out.write(buffer,0,count); }
    bytes=out.toByteArray();
   }
   String filename=originalName==null||originalName.isBlank()?(identity?"identity-document":"qualification-document"):originalName;
   filename=filename.replace('\r','_').replace('\n','_').replace('/', '_').replace((char)92, '_').replace((char)34, '_').trim();
   if(filename.isBlank()) filename=identity?"identity-document":"qualification-document";
   String lower=filename.toLowerCase(Locale.ROOT);
   MediaType media=lower.endsWith(".pdf")?MediaType.APPLICATION_PDF:
    (lower.endsWith(".png")?MediaType.IMAGE_PNG:(lower.endsWith(".jpg")||lower.endsWith(".jpeg")?MediaType.IMAGE_JPEG:(lower.endsWith(".webp")?MediaType.parseMediaType("image/webp"):MediaType.APPLICATION_OCTET_STREAM)));
   HttpHeaders headers=new HttpHeaders();
   headers.setContentType(media);
   headers.setContentLength(bytes.length);
   headers.setContentDisposition(ContentDisposition.attachment().filename(filename,StandardCharsets.UTF_8).build());
   headers.set("X-Content-Type-Options","nosniff");
   headers.setCacheControl("private, no-store");
   return ResponseEntity.ok().headers(headers).body(bytes);
  } catch(org.springframework.web.server.ResponseStatusException ex) { throw ex; }
    catch(Exception ex) { throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_GATEWAY,"Unable to download the uploaded document.",ex); }
  finally { if(connection!=null) connection.disconnect(); }
 }

 @GetMapping("/admin/tutor-connect/applications") public String queue(Model m){m.addAttribute("profiles",profiles.findTop300ByOrderByUpdatedAtDesc());return "admin/tutor-connect-applications";}
 @GetMapping("/admin/tutor-connect/applications/{id}") public String detail(@PathVariable String id,Model m){m.addAttribute("profile",profiles.findById(id).orElseThrow());return "admin/tutor-connect-application-detail";}
 @PostMapping("/admin/tutor-connect/applications/{id}/document") public String verifyDoc(@PathVariable String id,@RequestParam String type,@RequestParam String status,Principal p,RedirectAttributes ra){try{service.verifyDocument(profiles.findById(id).orElseThrow(),type,status,p.getName());audit.record(p.getName(),"TEACHER_DOCUMENT_"+status,"TEACHER_PROFILE",id,type+" document "+status);ra.addFlashAttribute("successMessage","Document verification updated.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/tutor-connect/applications/"+id;}
 @PostMapping("/admin/tutor-connect/applications/{id}/decision") public String decision(@PathVariable String id,@RequestParam String decision,@RequestParam(required=false) String note,Principal p,RedirectAttributes ra){try{service.decide(profiles.findById(id).orElseThrow(),decision,note,p.getName());audit.record(p.getName(),"TEACHER_APPLICATION_"+decision,"TEACHER_PROFILE",id,"Teacher application decision: "+decision);ra.addFlashAttribute("successMessage","Tutor application status updated.");}catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}return "redirect:/admin/tutor-connect/applications/"+id;}
 private void normalizeCatalogue(TutorProfile profile){
  if(profile.getGrades()==null)profile.setGrades(new ArrayList<>());
  if(profile.getPendingGrades()==null)profile.setPendingGrades(new ArrayList<>());
  if(profile.getPendingSubjects()==null)profile.setPendingSubjects(new ArrayList<>());
  if(profile.getSubjects()==null)profile.setSubjects(new ArrayList<>());
  if(profile.getSubjectsByClass()==null)profile.setSubjectsByClass(new java.util.LinkedHashMap<>());
  if(profile.getPendingSubjectsByClass()==null)profile.setPendingSubjectsByClass(new java.util.LinkedHashMap<>());
 }
}
