package com.asmj.marketplace.resume;

import com.asmj.marketplace.service.CloudinaryImageService;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/careers/resumes")
public class ResumeController {
    private final ResumeProfileRepository repository;
    private final CloudinaryImageService images;
    private final ResumeAiService ai;
    private final ResumeExportService exports;
    public ResumeController(ResumeProfileRepository repository, CloudinaryImageService images, ResumeAiService ai, ResumeExportService exports) {
        this.repository=repository; this.images=images; this.ai=ai; this.exports=exports;
    }
    @GetMapping public String list(Authentication auth, Model model) {
        model.addAttribute("resumes",repository.findByOwnerEmailOrderByUpdatedAtDesc(auth.getName()));
        return "resume/list";
    }
    @GetMapping("/new") public String createForm(Model model) {
        ResumeProfile resume=new ResumeProfile(); resume.setTemplate("CLASSIC");
        model.addAttribute("resume",resume); model.addAttribute("isNew",true); return "resume/editor";
    }
    @PostMapping public String create(@ModelAttribute ResumeProfile form, Authentication auth,
            @RequestParam(value="photo",required=false) MultipartFile photo, RedirectAttributes flash) {
        try {
            form.setId(null); form.setOwnerEmail(auth.getName()); form.setCreatedAt(Instant.now()); form.setUpdatedAt(Instant.now());
            if(photo!=null&&!photo.isEmpty()) form.setPhotographUrl(uploadPhoto(photo));
            normalise(form); repository.save(form); flash.addFlashAttribute("success","Your resume has been saved.");
            return "redirect:/careers/resumes/"+form.getId()+"/edit";
        } catch(Exception ex) { flash.addFlashAttribute("error",safeMessage(ex)); return "redirect:/careers/resumes/new"; }
    }
    @GetMapping("/{id}/edit") public String edit(@PathVariable String id, Authentication auth, Model model) {
        ResumeProfile resume=owned(id,auth); model.addAttribute("resume",resume); model.addAttribute("isNew",false); return "resume/editor";
    }
    @PostMapping("/{id}") public String update(@PathVariable String id, @ModelAttribute ResumeProfile form, Authentication auth,
            @RequestParam(value="photo",required=false) MultipartFile photo, RedirectAttributes flash) {
        try {
            ResumeProfile existing=owned(id,auth);
            existing.setTitle(form.getTitle()); existing.setTemplate(validTemplate(form.getTemplate()));
            existing.setFullName(form.getFullName()); existing.setEmail(form.getEmail()); existing.setPhone(form.getPhone()); existing.setCity(form.getCity());
            existing.setHeadline(form.getHeadline()); existing.setSummary(form.getSummary()); existing.setEducation(form.getEducation());
            existing.setExperience(form.getExperience()); existing.setSkills(form.getSkills()); existing.setProjects(form.getProjects());
            existing.setCertifications(form.getCertifications()); existing.setAchievements(form.getAchievements()); existing.setLanguages(form.getLanguages());
            if(photo!=null&&!photo.isEmpty()) existing.setPhotographUrl(uploadPhoto(photo));
            existing.setUpdatedAt(Instant.now()); repository.save(existing); flash.addFlashAttribute("success","Resume updated.");
        } catch(Exception ex) { flash.addFlashAttribute("error",safeMessage(ex)); }
        return "redirect:/careers/resumes/"+id+"/edit";
    }
    @PostMapping("/{id}/ai-improve") public String improve(@PathVariable String id, @RequestParam String section, Authentication auth, RedirectAttributes flash) {
        try {
            ResumeProfile r=owned(id,auth); String source=valueFor(r,section); String improved=ai.improve(section,source);
            setValue(r,section,improved); r.setUpdatedAt(Instant.now()); repository.save(r);
            flash.addFlashAttribute("success","Gemini suggested an improvement. Please review it before using it.");
        } catch(Exception ex) { flash.addFlashAttribute("error",safeMessage(ex)); }
        return "redirect:/careers/resumes/"+id+"/edit";
    }
    @GetMapping("/{id}/preview") public String preview(@PathVariable String id, Authentication auth, Model model) {
        model.addAttribute("resume", owned(id, auth));
        return "resume/preview";
    }
    @GetMapping("/{id}/download.pdf") public ResponseEntity<byte[]> downloadPdf(@PathVariable String id, Authentication auth) {
        ResumeProfile resume = owned(id, auth); byte[] bytes = exports.createPdf(resume);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileBase(resume) + ".pdf\"")
                .body(bytes);
    }
    @GetMapping("/{id}/download.docx") public ResponseEntity<byte[]> downloadDocx(@PathVariable String id, Authentication auth) {
        ResumeProfile resume = owned(id, auth); byte[] bytes = exports.createDocx(resume);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileBase(resume) + ".docx\"")
                .body(bytes);
    }
    private String fileBase(ResumeProfile r) {
        String value = r.getTitle() == null ? "asmj-resume" : r.getTitle().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        return value.isBlank() ? "asmj-resume" : value;
    }
    @PostMapping("/{id}/delete") public String delete(@PathVariable String id, Authentication auth, RedirectAttributes flash) {
        repository.delete(owned(id,auth)); flash.addFlashAttribute("success","Resume deleted."); return "redirect:/careers/resumes";
    }
    private ResumeProfile owned(String id,Authentication auth) {
        return repository.findByIdAndOwnerEmail(id,auth.getName()).orElseThrow(() -> new IllegalArgumentException("Resume not found."));
    }
    private String uploadPhoto(MultipartFile photo) {
        Map<String,Object> uploaded=images.uploadMarketplaceImage(photo,"resumes"); Object url=uploaded.get("secure_url");
        if(url==null) throw new IllegalStateException("Photo upload did not return a secure URL."); return url.toString();
    }
    private void normalise(ResumeProfile r) { r.setTemplate(validTemplate(r.getTemplate())); r.setTitle(trim(r.getTitle(),100)); r.setFullName(trim(r.getFullName(),120)); }
    private String validTemplate(String v) { return switch(v==null?"":v.toUpperCase()) {case "MODERN","CREATIVE","FRESHER" -> v.toUpperCase(); default -> "CLASSIC";}; }
    private String trim(String v,int max) { if(v==null)return ""; v=v.trim(); return v.length()>max?v.substring(0,max):v; }
    private String safeMessage(Exception ex) { return ex.getMessage()==null?"Unable to complete this action.":ex.getMessage(); }
    private String valueFor(ResumeProfile r,String s) { return switch(s) {case "summary"->r.getSummary();case "experience"->r.getExperience();case "skills"->r.getSkills();case "projects"->r.getProjects();case "headline"->r.getHeadline();default->throw new IllegalArgumentException("Invalid section.");}; }
    private void setValue(ResumeProfile r,String s,String v) { switch(s) {case "summary"->r.setSummary(v);case "experience"->r.setExperience(v);case "skills"->r.setSkills(v);case "projects"->r.setProjects(v);case "headline"->r.setHeadline(v);default->throw new IllegalArgumentException("Invalid section.");} }
}
