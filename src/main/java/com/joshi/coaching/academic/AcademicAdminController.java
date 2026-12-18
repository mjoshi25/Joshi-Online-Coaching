package com.joshi.coaching.academic;

import com.joshi.coaching.service.AdminAuditService;
import com.joshi.coaching.service.CloudinaryImageService;
import java.security.Principal;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/academics")
public class AcademicAdminController {
    private final AcademicYearRepository years;
    private final AcademicClassRepository classes;
    private final AcademicSubjectRepository subjects;
    private final AcademicChapterRepository chapters;
    private final StudyMaterialRepository materials;
    private final CloudinaryImageService uploads;
    private final AdminAuditService audit;

    public AcademicAdminController(AcademicYearRepository years, AcademicClassRepository classes,
            AcademicSubjectRepository subjects, AcademicChapterRepository chapters,
            StudyMaterialRepository materials, CloudinaryImageService uploads, AdminAuditService audit) {
        this.years=years; this.classes=classes; this.subjects=subjects; this.chapters=chapters;
        this.materials=materials; this.uploads=uploads; this.audit=audit;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("pageTitle", "Academic management");
        model.addAttribute("years", years.findAllByOrderByCreatedAtDesc());
        model.addAttribute("classes", classes.findAllByOrderByCreatedAtDesc());
        model.addAttribute("subjects", subjects.findAllByOrderByCreatedAtDesc());
        model.addAttribute("chapters", chapters.findAllByOrderByCreatedAtDesc());
        model.addAttribute("materials", materials.findAllByOrderByCreatedAtDesc());
        return "admin/academics";
    }

    @PostMapping("/years")
    public String addYear(@RequestParam String name, @RequestParam String startDate,
            @RequestParam String endDate, Principal principal, RedirectAttributes redirect) {
        try {
            require(name, "Academic year", 30);
            if (startDate.compareTo(endDate)>0) throw new IllegalArgumentException("Start date must be before end date.");
            AcademicYear item=new AcademicYear(); item.setName(name.trim()); item.setStartDate(startDate);
            item.setEndDate(endDate); item.setStatus("ACTIVE"); years.save(item);
            record(principal,"ACADEMIC_YEAR_CREATED",item.getId(),"Created academic year "+item.getName());
            redirect.addFlashAttribute("successMessage","Academic year created.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    @PostMapping("/classes")
    public String addClass(@RequestParam String board,@RequestParam String grade,
            @RequestParam String displayName,@RequestParam(required=false) String description,
            Principal principal,RedirectAttributes redirect) {
        try {
            require(board,"Board",40); require(grade,"Class / grade",30); require(displayName,"Class name",80);
            AcademicClass item=new AcademicClass(); item.setBoard(board.trim()); item.setGrade(grade.trim());
            item.setDisplayName(displayName.trim()); item.setDescription(limit(description,500)); classes.save(item);
            record(principal,"ACADEMIC_CLASS_CREATED",item.getId(),"Created "+item.getDisplayName());
            redirect.addFlashAttribute("successMessage","Class / grade created.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    @PostMapping("/subjects")
    public String addSubject(@RequestParam String classId,@RequestParam String name,
            @RequestParam(required=false) String code,@RequestParam(required=false) String description,
            Principal principal,RedirectAttributes redirect) {
        try {
            require(classId,"Class",80); require(name,"Subject",80);
            AcademicClass parent=classes.findById(classId).orElseThrow(()->new IllegalArgumentException("Select a valid class."));
            AcademicSubject item=new AcademicSubject(); item.setClassId(parent.getId());
            item.setClassName(parent.getDisplayName()); item.setName(name.trim());
            item.setCode(limit(code,20)); item.setDescription(limit(description,500)); subjects.save(item);
            record(principal,"ACADEMIC_SUBJECT_CREATED",item.getId(),"Created subject "+item.getName());
            redirect.addFlashAttribute("successMessage","Subject created.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    @PostMapping("/chapters")
    public String addChapter(@RequestParam String subjectId,@RequestParam String title,
            @RequestParam(defaultValue="1") int sequence,@RequestParam(required=false) String description,
            Principal principal,RedirectAttributes redirect) {
        try {
            require(subjectId,"Subject",80); require(title,"Chapter title",120);
            if(sequence<1||sequence>999) throw new IllegalArgumentException("Chapter order must be between 1 and 999.");
            AcademicSubject parent=subjects.findById(subjectId).orElseThrow(()->new IllegalArgumentException("Select a valid subject."));
            AcademicChapter item=new AcademicChapter(); item.setSubjectId(parent.getId());
            item.setSubjectName(parent.getName()); item.setTitle(title.trim()); item.setSequence(sequence);
            item.setDescription(limit(description,1000)); chapters.save(item);
            record(principal,"ACADEMIC_CHAPTER_CREATED",item.getId(),"Created chapter "+item.getTitle());
            redirect.addFlashAttribute("successMessage","Chapter created.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    @PostMapping("/materials")
    public String addMaterial(@RequestParam String chapterId,@RequestParam String title,
            @RequestParam(required=false) String description,@RequestParam("file") MultipartFile file,
            Principal principal,RedirectAttributes redirect) {
        try {
            require(chapterId,"Chapter",80); require(title,"Material title",120);
            AcademicChapter chapter=chapters.findById(chapterId).orElseThrow(()->new IllegalArgumentException("Select a valid chapter."));
            Map<String,Object> uploaded=uploads.uploadDocument(file,"academic-materials");
            String url=String.valueOf(uploaded.get("secure_url"));
            if(!StringUtils.hasText(url)||"null".equals(url)) throw new IllegalStateException("Upload did not return a secure file URL.");
            StudyMaterial item=new StudyMaterial(); item.setChapterId(chapter.getId());
            item.setChapterTitle(chapter.getTitle()); item.setTitle(title.trim());
            item.setDescription(limit(description,1000)); item.setFileUrl(url);
            item.setFileType(file.getContentType()); item.setUploadedBy(principal==null?"admin":principal.getName());
            materials.save(item);
            record(principal,"STUDY_MATERIAL_UPLOADED",item.getId(),"Uploaded "+item.getTitle());
            redirect.addFlashAttribute("successMessage","Study material uploaded.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    @PostMapping("/{kind}/{id}/toggle")
    public String toggle(@PathVariable String kind,@PathVariable String id,Principal principal,RedirectAttributes redirect) {
        try {
            switch(kind) {
                case "classes" -> { AcademicClass x=classes.findById(id).orElseThrow(); x.setActive(!x.isActive()); classes.save(x); record(principal,"ACADEMIC_CLASS_STATUS",id,"Class active="+x.isActive()); }
                case "subjects" -> { AcademicSubject x=subjects.findById(id).orElseThrow(); x.setActive(!x.isActive()); subjects.save(x); record(principal,"ACADEMIC_SUBJECT_STATUS",id,"Subject active="+x.isActive()); }
                case "chapters" -> { AcademicChapter x=chapters.findById(id).orElseThrow(); x.setActive(!x.isActive()); chapters.save(x); record(principal,"ACADEMIC_CHAPTER_STATUS",id,"Chapter active="+x.isActive()); }
                default -> throw new IllegalArgumentException("Unsupported academic record type.");
            }
            redirect.addFlashAttribute("successMessage","Academic record status updated.");
        } catch(RuntimeException ex){ redirect.addFlashAttribute("errorMessage",ex.getMessage()); }
        return "redirect:/admin/academics";
    }

    private void record(Principal p,String action,String id,String summary){audit.record(p==null?"system":p.getName(),action,"ACADEMIC_RECORD",id,summary);}
    private void require(String value,String label,int max){if(!StringUtils.hasText(value)||value.trim().length()>max)throw new IllegalArgumentException(label+" is required and must be at most "+max+" characters.");}
    private String limit(String value,int max){if(value==null)return ""; if(value.length()>max)throw new IllegalArgumentException("Description is too long."); return value.trim();}
}
