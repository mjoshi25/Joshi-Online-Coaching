package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.service.CloudinaryImageService;
import org.springframework.web.multipart.MultipartFile;
import java.util.HashMap;
import java.security.Principal;
import java.time.Instant;
import java.util.Map;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class TutorWhiteboardController {
    private final UserAccountRepository users;
    private final TutorClassroomService classroom;
    private final MongoTemplate mongo;
    private final CloudinaryImageService uploads;
    private final TutorSavedLessonRepository savedLessons;

    public TutorWhiteboardController(UserAccountRepository users, TutorClassroomService classroom, MongoTemplate mongo, CloudinaryImageService uploads, TutorSavedLessonRepository savedLessons) {
        this.users=users; this.classroom=classroom; this.mongo=mongo; this.uploads=uploads; this.savedLessons=savedLessons;
    }
    private UserAccount account(Principal p) {
        return users.findByEmailIgnoreCase(p.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private TutorClassSession session(UserAccount u, String id) {
        try { return classroom.getSessionFor(u,id); }
        catch (RuntimeException ex) { throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not a participant in this class."); }
    }
    private TutorWhiteboardState state(TutorClassSession s) {
        TutorWhiteboardState existing=mongo.findById(s.getId(), TutorWhiteboardState.class);
        if (existing != null) return existing;
        TutorWhiteboardState x=new TutorWhiteboardState();
        x.setSessionId(s.getId()); x.setAgreementId(s.getAgreementId());
        x.setTutorUserId(s.getTutorUserId()); x.setParentUserId(s.getParentUserId());
        return mongo.save(x);
    }

    @GetMapping("/tutor-connect/classroom/sessions/{id}/whiteboard")
    public String page(@PathVariable String id, Principal p, Model model) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        model.addAttribute("classSession",s);
        model.addAttribute("isTutor",u.getId().equals(s.getTutorUserId()));
        model.addAttribute("pageTitle","Classroom Whiteboard");
        return "tutor/whiteboard";
    }

    @GetMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard")
    @ResponseBody
    public Map<String,Object> read(@PathVariable String id, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id); TutorWhiteboardState x=state(s);
        Map<String,Object> result=new HashMap<>();
        result.put("boardJson",x.getBoardJson()); result.put("studentWriteEnabled",x.isStudentWriteEnabled());
        result.put("updatedAt",x.getUpdatedAt().toString()); result.put("isTutor",u.getId().equals(s.getTutorUserId()));
        result.put("worksheetUrl",x.getWorksheetUrl()); result.put("worksheetName",x.getWorksheetName());
        return result;
    }

    @PutMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard")
    @ResponseBody
    public Map<String,Object> save(@PathVariable String id, @RequestBody Map<String,String> body, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id); TutorWhiteboardState x=state(s);
        boolean tutor=u.getId().equals(s.getTutorUserId());
        if (!tutor && !x.isStudentWriteEnabled()) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"The teacher has not enabled student drawing.");
        String expected=body.getOrDefault("expectedUpdatedAt","");
        if (expected.isBlank() || !expected.equals(x.getUpdatedAt().toString()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"The board changed in another participant window. Refresh the board before saving again.");
        String json=body.getOrDefault("boardJson","");
        if (json.length()>500_000) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Whiteboard content is too large.");
        if (!json.startsWith("{") || !json.endsWith("}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid whiteboard data.");
        Instant now=Instant.now();
        Query versionQuery=Query.query(Criteria.where("_id").is(s.getId()).and("updatedAt").is(x.getUpdatedAt()));
        Update update=new Update().set("boardJson",json).set("updatedAt",now);
        if (mongo.updateFirst(versionQuery,update,TutorWhiteboardState.class).getMatchedCount()==0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"The board changed in another participant window. Refresh the board before saving again.");
        return Map.of("saved",true,"updatedAt",now.toString());
    }

    @GetMapping("/tutor-connect/classroom/sessions/{id}/lessons")
    public String lessons(@PathVariable String id, Principal p, Model model) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        model.addAttribute("classSession",s);
        model.addAttribute("savedLessons",savedLessons.findBySessionIdOrderBySavedAtDesc(id));
        return "tutor/saved-lessons";
    }

    @PostMapping("/api/tutor-connect/classroom/sessions/{id}/lessons")
    @ResponseBody
    public Map<String,Object> saveLesson(@PathVariable String id, @RequestBody Map<String,String> body, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        String json=body.getOrDefault("boardJson", "");
        String title=body.getOrDefault("title", "Lesson").trim();
        if(json.length()>500_000 || !json.startsWith("{") || !json.endsWith("}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or oversized lesson board.");
        if(title.isBlank() || title.length()>120) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a lesson title up to 120 characters.");
        TutorSavedLesson lesson=new TutorSavedLesson();
        lesson.setSessionId(s.getId()); lesson.setAgreementId(s.getAgreementId());
        lesson.setTutorUserId(s.getTutorUserId()); lesson.setParentUserId(s.getParentUserId());
        lesson.setSubject(s.getSubject()); lesson.setStudentDisplayName(s.getStudentDisplayName());
        lesson.setTitle(title); lesson.setBoardJson(json); savedLessons.save(lesson);
        return Map.of("saved",true,"lessonId",lesson.getId(),"savedAt",lesson.getSavedAt().toString());
    }

    @GetMapping("/api/tutor-connect/classroom/lessons/{lessonId}")
    @ResponseBody
    public Map<String,Object> readLesson(@PathVariable String lessonId, Principal p) {
        UserAccount u=account(p);
        TutorSavedLesson lesson=savedLessons.findById(lessonId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Saved lesson not found."));
        if(!u.getId().equals(lesson.getTutorUserId()) && !u.getId().equals(lesson.getParentUserId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You cannot access this saved lesson.");
        return Map.of("id",lesson.getId(),"sessionId",lesson.getSessionId(),"title",lesson.getTitle(),"boardJson",lesson.getBoardJson(),"savedAt",lesson.getSavedAt().toString());
    }

    @PostMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard/worksheet")
    @ResponseBody
    public Map<String,Object> uploadWorksheet(@PathVariable String id, @RequestParam("file") MultipartFile file, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        if (!u.getId().equals(s.getTutorUserId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the assigned tutor can upload a worksheet.");
        if (file==null || file.isEmpty() || file.getSize()>8L*1024*1024) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select a PDF up to 8 MB.");
        String name=file.getOriginalFilename()==null?"worksheet.pdf":file.getOriginalFilename();
        if (!name.toLowerCase(java.util.Locale.ROOT).endsWith(".pdf") || !"application/pdf".equalsIgnoreCase(file.getContentType()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only PDF worksheets are accepted.");
        try {
            Map<String,Object> uploaded=uploads.uploadDocument(file,"asmj-marketplace/tutor-connect/worksheets");
            Object url=uploaded.get("secure_url");
            if(url==null) throw new IllegalStateException("Upload did not return a secure URL.");
            TutorWhiteboardState x=state(s); x.setWorksheetUrl(String.valueOf(url)); x.setWorksheetName(name); x.setUpdatedAt(Instant.now()); mongo.save(x);
            return Map.of("worksheetUrl",x.getWorksheetUrl(),"worksheetName",x.getWorksheetName());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage());
        }
    }

    @PostMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard/permissions")
    @ResponseBody
    public Map<String,Object> permission(@PathVariable String id, @RequestBody Map<String,Boolean> body, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        if (!u.getId().equals(s.getTutorUserId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the assigned teacher can change whiteboard permissions.");
        TutorWhiteboardState x=state(s); x.setStudentWriteEnabled(Boolean.TRUE.equals(body.get("studentWriteEnabled")));
        x.setUpdatedAt(Instant.now()); mongo.save(x);
        return Map.of("studentWriteEnabled",x.isStudentWriteEnabled());
    }
}
