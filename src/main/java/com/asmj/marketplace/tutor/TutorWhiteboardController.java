package com.asmj.marketplace.tutor;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.security.Principal;
import java.time.Instant;
import java.util.Map;
import org.springframework.data.mongodb.core.MongoTemplate;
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

    public TutorWhiteboardController(UserAccountRepository users, TutorClassroomService classroom, MongoTemplate mongo) {
        this.users=users; this.classroom=classroom; this.mongo=mongo;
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
        return x;
    }

    @GetMapping("/tutor-connect/classroom/sessions/{id}/whiteboard")
    public String page(@PathVariable String id, Principal p, Model model) {
        UserAccount u=account(p); TutorClassSession s=session(u,id);
        model.addAttribute("session",s);
        model.addAttribute("isTutor",u.getId().equals(s.getTutorUserId()));
        model.addAttribute("pageTitle","Classroom Whiteboard");
        return "tutor/whiteboard";
    }

    @GetMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard")
    @ResponseBody
    public Map<String,Object> read(@PathVariable String id, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id); TutorWhiteboardState x=state(s);
        return Map.of("boardJson",x.getBoardJson(),"studentWriteEnabled",x.isStudentWriteEnabled(),
                "updatedAt",x.getUpdatedAt().toString(),"isTutor",u.getId().equals(s.getTutorUserId()));
    }

    @PutMapping("/api/tutor-connect/classroom/sessions/{id}/whiteboard")
    @ResponseBody
    public Map<String,Object> save(@PathVariable String id, @RequestBody Map<String,String> body, Principal p) {
        UserAccount u=account(p); TutorClassSession s=session(u,id); TutorWhiteboardState x=state(s);
        boolean tutor=u.getId().equals(s.getTutorUserId());
        if (!tutor && !x.isStudentWriteEnabled()) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"The teacher has not enabled student drawing.");
        String json=body.getOrDefault("boardJson","");
        if (json.length()>500_000) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Whiteboard content is too large.");
        if (!json.startsWith("{") || !json.endsWith("}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid whiteboard data.");
        x.setBoardJson(json); x.setUpdatedAt(Instant.now()); mongo.save(x);
        return Map.of("saved",true,"updatedAt",x.getUpdatedAt().toString());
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
