package com.asmj.marketplace.resume;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

@Service
public class ResumeExportService {
    private final SpringTemplateEngine templates;
    public ResumeExportService(SpringTemplateEngine templates) { this.templates = templates; }

    public byte[] createPdf(ResumeProfile resume) {
        try {
            Context context = new Context(); context.setVariable("resume", resume);
            String html = templates.process("resume/preview-print", context);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode(); builder.withHtmlContent(html, null); builder.toStream(out); builder.run();
            return out.toByteArray();
        } catch (Exception ex) { throw new IllegalStateException("Unable to generate PDF. Please check the resume details and try again.", ex); }
    }

    public byte[] createDocx(ResumeProfile r) {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFParagraph name = doc.createParagraph(); name.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun nr = name.createRun(); nr.setText(text(r.getFullName(), "Your Name")); nr.setBold(true); nr.setFontSize(22); nr.setColor("263B53");
            addCentered(doc, r.getHeadline());
            addCentered(doc, join(r.getEmail(), r.getPhone(), r.getCity()));
            addSection(doc, "PROFESSIONAL SUMMARY", r.getSummary());
            addSection(doc, "EDUCATION", r.getEducation());
            addSection(doc, "WORK EXPERIENCE", r.getExperience());
            addSection(doc, "SKILLS", r.getSkills());
            addSection(doc, "PROJECTS", r.getProjects());
            addSection(doc, "CERTIFICATIONS", r.getCertifications());
            addSection(doc, "ACHIEVEMENTS", r.getAchievements());
            addSection(doc, "LANGUAGES", r.getLanguages());
            doc.write(out); return out.toByteArray();
        } catch (IOException ex) { throw new IllegalStateException("Unable to generate DOCX.", ex); }
    }
    private void addCentered(XWPFDocument d, String value) { if (blank(value)) return; XWPFParagraph p=d.createParagraph(); p.setAlignment(ParagraphAlignment.CENTER); p.createRun().setText(value.trim()); }
    private void addSection(XWPFDocument d, String heading, String value) {
        if (blank(value)) return; XWPFParagraph h=d.createParagraph(); h.setSpacingBefore(180); XWPFRun hr=h.createRun(); hr.setText(heading); hr.setBold(true); hr.setFontSize(11); hr.setColor("64248A");
        for (String line : value.split("\\R")) { if (line.isBlank()) continue; XWPFParagraph p=d.createParagraph(); p.setSpacingAfter(50); p.createRun().setText(line); }
    }
    private String join(String... values) { return java.util.Arrays.stream(values).filter(v -> !blank(v)).map(String::trim).collect(java.util.stream.Collectors.joining("  |  ")); }
    private boolean blank(String v) { return v == null || v.isBlank(); }
    private String text(String v, String fallback) { return blank(v) ? fallback : v.trim(); }
}
