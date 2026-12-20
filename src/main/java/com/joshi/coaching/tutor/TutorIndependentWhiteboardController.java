package com.joshi.coaching.tutor;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.service.CloudinaryImageService;
import java.security.Principal;
import java.time.Instant;
import java.util.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TutorIndependentWhiteboardController {
 private final UserAccountRepository users;
 private final TutorProfileRepository profiles;
 private final TutorIndependentWhiteboardRoomRepository rooms;
 private final MongoTemplate mongo;
 private final CloudinaryImageService uploads;
 public TutorIndependentWhiteboardController(UserAccountRepository u,TutorProfileRepository p,TutorIndependentWhiteboardRoomRepository r,MongoTemplate m,CloudinaryImageService c){users=u;profiles=p;rooms=r;mongo=m;uploads=c;}
 private UserAccount account(Principal p){if(p==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);return users.findByEmailIgnoreCase(p.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 private TutorProfile approvedTutor(UserAccount u){TutorProfile t=profiles.findByUserId(u.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"Teacher profile not found."));if(!"APPROVED".equals(t.getApplicationStatus())||!"VERIFIED".equals(t.getIdentityVerificationStatus())||t.getRegistrationValidUntil()==null||!t.getRegistrationValidUntil().isAfter(Instant.now()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Your teacher profile must be approved, verified and active.");return t;}
 private TutorIndependentWhiteboardRoom room(UserAccount u,String id){TutorIndependentWhiteboardRoom r=rooms.findById(id).filter(TutorIndependentWhiteboardRoom::isActive).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(!r.getTutorUserId().equals(u.getId())&&!r.getParticipantUserIds().contains(u.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not invited to this whiteboard.");return r;}
 private TutorWhiteboardState state(TutorIndependentWhiteboardRoom r){TutorWhiteboardState x=mongo.findById(r.getId(),TutorWhiteboardState.class);if(x!=null)return x;x=new TutorWhiteboardState();x.setSessionId(r.getId());x.setTutorUserId(r.getTutorUserId());x.setBoardJson("{\"strokes\":[]}");return mongo.save(x);}
 @GetMapping("/tutor-connect/teaching/whiteboard")
 public String home(Principal p,Model m){UserAccount u=account(p);approvedTutor(u);m.addAttribute("rooms",rooms.findByTutorUserIdOrderByUpdatedAtDesc(u.getId()));m.addAttribute("pageTitle","Online Whiteboard");return "tutor/independent-whiteboards";}
 @PostMapping("/tutor-connect/teaching/whiteboard")
 public String create(@RequestParam String title,@RequestParam(defaultValue="LESSON") String purpose,Principal p,RedirectAttributes ra){UserAccount u=account(p);approvedTutor(u);if(!StringUtils.hasText(title)||title.trim().length()>100||!List.of("DEMO","LESSON","PREPARATION").contains(purpose))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a title and valid board purpose.");TutorIndependentWhiteboardRoom r=new TutorIndependentWhiteboardRoom();r.setTutorUserId(u.getId());r.setTitle(title.trim());r.setPurpose(purpose);r.setInviteCode(UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase(Locale.ROOT));rooms.save(r);state(r);return "redirect:/tutor-connect/teaching/whiteboard/"+r.getId();}
 @GetMapping("/tutor-connect/teaching/whiteboard/{id}")
 public String open(@PathVariable String id,Principal p,Model m){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);m.addAttribute("boardId",r.getId());m.addAttribute("boardTitle",r.getTitle());m.addAttribute("boardPurpose",r.getPurpose());m.addAttribute("inviteCode",r.getInviteCode());m.addAttribute("isTutor",r.getTutorUserId().equals(u.getId()));m.addAttribute("pageTitle",r.getTitle()+" · Whiteboard");m.addAttribute("apiBase","/api/tutor-connect/independent-whiteboards/"+r.getId());return "tutor/independent-whiteboard";}
 @GetMapping("/tutor-connect/whiteboard/join/{code}")
 public String joinPage(@PathVariable String code,Principal p,Model m){account(p);TutorIndependentWhiteboardRoom r=rooms.findByInviteCodeAndActiveTrue(code.toUpperCase(Locale.ROOT)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Invitation not found or expired."));m.addAttribute("room",r);return "tutor/whiteboard-join";}
 @PostMapping("/tutor-connect/whiteboard/join/{code}")
 public String join(@PathVariable String code,Principal p,RedirectAttributes ra){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=rooms.findByInviteCodeAndActiveTrue(code.toUpperCase(Locale.ROOT)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(r.getTutorUserId().equals(u.getId()))return "redirect:/tutor-connect/teaching/whiteboard/"+r.getId();if(u.getId().equals(r.getTutorUserId()))return "redirect:/tutor-connect/teaching/whiteboard/"+r.getId();if(!r.getParticipantUserIds().contains(u.getId()))r.getParticipantUserIds().add(u.getId());r.setUpdatedAt(Instant.now());rooms.save(r);return "redirect:/tutor-connect/teaching/whiteboard/"+r.getId();}
 @GetMapping("/api/tutor-connect/independent-whiteboards/{id}")
 @ResponseBody public Map<String,Object> read(@PathVariable String id,Principal p){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);TutorWhiteboardState x=state(r);Map<String,Object> out=new HashMap<>();out.put("boardJson",x.getBoardJson());out.put("studentWriteEnabled",x.isStudentWriteEnabled());out.put("updatedAt",x.getUpdatedAt().toString());out.put("isTutor",r.getTutorUserId().equals(u.getId()));out.put("worksheetUrl",x.getWorksheetUrl());out.put("worksheetName",x.getWorksheetName());return out;}
 @PutMapping("/api/tutor-connect/independent-whiteboards/{id}")
 @ResponseBody public Map<String,Object> save(@PathVariable String id,@RequestBody Map<String,String> body,Principal p){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);TutorWhiteboardState x=state(r);boolean tutor=r.getTutorUserId().equals(u.getId());if(!tutor&&!x.isStudentWriteEnabled())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"The teacher has not enabled participant drawing.");String expected=body.getOrDefault("expectedUpdatedAt","");if(expected.isBlank()||!expected.equals(x.getUpdatedAt().toString()))throw new ResponseStatusException(HttpStatus.CONFLICT,"The board changed in another window. Refresh before saving.");String json=body.getOrDefault("boardJson","");if(json.length()>500_000||!json.startsWith("{")||!json.endsWith("}"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or oversized whiteboard data.");Instant now=Instant.now();Query q=Query.query(Criteria.where("_id").is(r.getId()).and("updatedAt").is(x.getUpdatedAt()));Update up=new Update().set("boardJson",json).set("updatedAt",now);if(mongo.updateFirst(q,up,TutorWhiteboardState.class).getMatchedCount()==0)throw new ResponseStatusException(HttpStatus.CONFLICT,"The board changed in another window. Refresh before saving.");r.setUpdatedAt(now);rooms.save(r);return Map.of("saved",true,"updatedAt",now.toString());}
 @PostMapping("/api/tutor-connect/independent-whiteboards/{id}/worksheet")
 @ResponseBody public Map<String,Object> worksheet(@PathVariable String id,@RequestParam("file") MultipartFile file,Principal p){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);if(!r.getTutorUserId().equals(u.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);if(file==null||file.isEmpty()||file.getSize()>8L*1024*1024||!file.getOriginalFilename().toLowerCase(Locale.ROOT).endsWith(".pdf")||!"application/pdf".equalsIgnoreCase(file.getContentType()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Upload a PDF up to 8 MB.");Map<String,Object> uploaded=uploads.uploadDocument(file,"joshi-online-coaching/worksheets");Object url=uploaded.get("secure_url");if(url==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Worksheet upload failed.");TutorWhiteboardState x=state(r);x.setWorksheetUrl(String.valueOf(url));x.setWorksheetName(file.getOriginalFilename());x.setUpdatedAt(Instant.now());mongo.save(x);return Map.of("worksheetUrl",x.getWorksheetUrl(),"worksheetName",x.getWorksheetName());}
 @PostMapping("/api/tutor-connect/independent-whiteboards/{id}/permissions")
 @ResponseBody public Map<String,Object> permission(@PathVariable String id,@RequestBody Map<String,Boolean> body,Principal p){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);if(!r.getTutorUserId().equals(u.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);TutorWhiteboardState x=state(r);x.setStudentWriteEnabled(Boolean.TRUE.equals(body.get("studentWriteEnabled")));x.setUpdatedAt(Instant.now());mongo.save(x);return Map.of("studentWriteEnabled",x.isStudentWriteEnabled());}
 @PostMapping("/tutor-connect/teaching/whiteboard/{id}/close")
 public String close(@PathVariable String id,Principal p,RedirectAttributes ra){UserAccount u=account(p);TutorIndependentWhiteboardRoom r=room(u,id);if(!r.getTutorUserId().equals(u.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);r.setActive(false);r.setUpdatedAt(Instant.now());rooms.save(r);ra.addFlashAttribute("successMessage","Whiteboard room closed.");return "redirect:/tutor-connect/teaching/whiteboard";}
}
