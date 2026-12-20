package com.joshi.coaching.marketing;

import com.joshi.coaching.model.UserAccount;
import com.joshi.coaching.repository.UserAccountRepository;
import com.joshi.coaching.tutor.TutorOffering;
import com.joshi.coaching.tutor.TutorOfferingRepository;
import com.joshi.coaching.tutor.TutorStudentProfile;
import com.joshi.coaching.tutor.TutorStudentProfileRepository;
import com.joshi.coaching.tutor.TutorStudentService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CoachingMarketingController {
 private final UserAccountRepository users; private final ReferralInviteRepository invites; private final ReferralSignupRepository signups;
 private final LearningCompetitionRepository competitions; private final LearningCompetitionEntryRepository entries;
 private final TutorStudentProfileRepository students; private final TutorOfferingRepository offerings;
 @Value("${app.whatsapp.number:}") private String whatsappNumber;
 @Value("${app.whatsapp.message:Hello, I would like to know more about Joshi Online Coaching.}") private String whatsappMessage;
 public CoachingMarketingController(UserAccountRepository u,ReferralInviteRepository i,ReferralSignupRepository s,LearningCompetitionRepository c,LearningCompetitionEntryRepository e,TutorStudentProfileRepository st,TutorOfferingRepository o){users=u;invites=i;signups=s;competitions=c;entries=e;students=st;offerings=o;}
 private UserAccount account(Principal p){return users.findByEmailIgnoreCase(p.getName()).orElseThrow();}
 private String slug(String v){return v==null?"":v.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","");}
 @GetMapping("/learn/{classSlug}/{subjectSlug}")
 public String landing(@PathVariable String classSlug,@PathVariable String subjectSlug,Model model){
  List<TutorOffering> matches=offerings.findByActiveTrueOrderByClassNameAscSubjectAsc().stream().filter(o->slug(o.getClassName()).equals(classSlug)&&slug(o.getSubject()).equals(subjectSlug)).toList();
  if(matches.isEmpty())throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
  model.addAttribute("className",matches.get(0).getClassName());model.addAttribute("subject",matches.get(0).getSubject());model.addAttribute("offerings",matches);
  model.addAttribute("pageTitle",matches.get(0).getSubject()+" Coaching for "+matches.get(0).getClassName());
  model.addAttribute("metaDescription","Explore verified "+matches.get(0).getSubject()+" teachers for "+matches.get(0).getClassName()+" at Joshi Online Coaching. Compare teaching modes and hourly fees.");
  return "marketing/subject-landing";
 }
 @GetMapping(value="/sitemap.xml",produces=MediaType.APPLICATION_XML_VALUE)
 @ResponseBody public String sitemap(HttpServletRequest request){
  String base=request.getScheme()+"://"+request.getServerName()+(request.getServerPort()==80||request.getServerPort()==443?"":":"+request.getServerPort())+request.getContextPath();
  StringBuilder xml=new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?><urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">");
  xml.append("<url><loc>").append(base).append("/</loc></url><url><loc>").append(base).append("/tutor-connect/classes</loc></url>");
  Set<String> seen=new LinkedHashSet<>();
  for(TutorOffering o:offerings.findByActiveTrueOrderByClassNameAscSubjectAsc()){String path="/learn/"+slug(o.getClassName())+"/"+slug(o.getSubject());if(seen.add(path))xml.append("<url><loc>").append(base).append(path).append("</loc></url>");}
  return xml.append("</urlset>").toString();
 }
 @GetMapping("/robots.txt") @ResponseBody public String robots(){return "User-agent: *\nAllow: /\nDisallow: /dashboard\nDisallow: /admin/\nSitemap: /sitemap.xml\n";}
 @GetMapping("/referrals")
 public String referral(Principal p,Model m,HttpServletRequest request){
  UserAccount u=account(p);ReferralInvite invite=invites.findByReferrerUserId(u.getId()).orElseGet(()->{ReferralInvite x=new ReferralInvite();x.setReferrerUserId(u.getId());x.setCode("JOC"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase(Locale.ROOT));return invites.save(x);});
  m.addAttribute("referralCode",invite.getCode());m.addAttribute("referralUrl",request.getScheme()+"://"+request.getServerName()+request.getContextPath()+"/register?ref="+invite.getCode());
  m.addAttribute("referrals",signups.findByReferrerUserIdOrderByCreatedAtDesc(u.getId()));return "marketing/referrals";
 }
 @GetMapping("/competitions")
 public String competitions(Principal p,Model m){
  LocalDate today=LocalDate.now();
  List<LearningCompetition> active=competitions.findByStatusOrderByStartDateAsc("PUBLISHED").stream().filter(c->c.getEndDate()==null||!c.getEndDate().isBefore(today)).toList();
  m.addAttribute("competitions",active);
  if(p!=null){UserAccount u=account(p);m.addAttribute("learners",students.findByGuardianUserIdOrderByCreatedAtDesc(u.getId()).stream().filter(x->x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).toList());m.addAttribute("myEntries",entries.findByParentUserIdOrderByCreatedAtDesc(u.getId()));}
  return "marketing/competitions";
 }
 @PostMapping("/competitions/{id}/enter")
 public String enter(@PathVariable String id,@RequestParam String learnerId,Principal p,RedirectAttributes ra){
  try{
   UserAccount parent=account(p);
   LearningCompetition c=competitions.findById(id).filter(x->"PUBLISHED".equals(x.getStatus())).orElseThrow(()->new IllegalArgumentException("This competition is not open."));
   LocalDate today=LocalDate.now();if((c.getStartDate()!=null&&today.isBefore(c.getStartDate()))||(c.getEndDate()!=null&&today.isAfter(c.getEndDate())))throw new IllegalArgumentException("Registration is not open for this competition.");
   TutorStudentProfile learner=students.findById(learnerId).filter(x->parent.getId().equals(x.getGuardianUserId())&&x.isGuardianConsent()&&TutorStudentService.CONSENT_VERSION.equals(x.getConsentVersion())).orElseThrow(()->new IllegalArgumentException("Choose a learner profile with current guardian consent."));
   if(StringUtils.hasText(c.getGrade())&&!c.getGrade().equalsIgnoreCase(learner.getGrade()))throw new IllegalArgumentException("This competition is for "+c.getGrade()+".");
   if(entries.findByCompetitionIdAndLearnerProfileId(id,learnerId).isPresent())throw new IllegalArgumentException("This learner is already registered.");
   LearningCompetitionEntry entry=new LearningCompetitionEntry();entry.setCompetitionId(id);entry.setLearnerProfileId(learnerId);entry.setParentUserId(parent.getId());entry.setLearnerName(learner.getStudentDisplayName());entries.save(entry);
   ra.addFlashAttribute("successMessage","Learner registered for the competition.");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/competitions";
 }
 @GetMapping("/admin/marketing/competitions")
 public String adminCompetitions(Model m){m.addAttribute("competitions",competitions.findAllByOrderByCreatedAtDesc());return "admin/marketing-competitions";}
 @PostMapping("/admin/marketing/competitions")
 public String saveCompetition(@RequestParam(required=false) String id,@RequestParam String title,@RequestParam String description,@RequestParam(required=false) String grade,@RequestParam(required=false) String subject,@RequestParam(required=false) String prizeDescription,@RequestParam(required=false) LocalDate startDate,@RequestParam(required=false) LocalDate endDate,@RequestParam(defaultValue="DRAFT") String status,RedirectAttributes ra){
  try{
   if(!StringUtils.hasText(title)||title.trim().length()>100)throw new IllegalArgumentException("Enter a competition title up to 100 characters.");
   if(!StringUtils.hasText(description)||description.trim().length()>1500)throw new IllegalArgumentException("Enter competition details up to 1,500 characters.");
   if(!List.of("DRAFT","PUBLISHED","CLOSED").contains(status))throw new IllegalArgumentException("Invalid competition status.");
   if(startDate!=null&&endDate!=null&&endDate.isBefore(startDate))throw new IllegalArgumentException("End date cannot be before start date.");
   LearningCompetition c=id==null||id.isBlank()?new LearningCompetition():competitions.findById(id).orElseThrow();
   c.setTitle(title.trim());c.setDescription(description.trim());c.setGrade(grade);c.setSubject(subject);c.setPrizeDescription(prizeDescription);c.setStartDate(startDate);c.setEndDate(endDate);c.setStatus(status);c.setUpdatedAt(java.time.Instant.now());competitions.save(c);ra.addFlashAttribute("successMessage","Competition saved.");
  }catch(RuntimeException ex){ra.addFlashAttribute("errorMessage",ex.getMessage());}
  return "redirect:/admin/marketing/competitions";
 }
 @GetMapping("/admin/marketing/competitions/{id}/entries")
 public String entries(@PathVariable String id,Model m){m.addAttribute("competition",competitions.findById(id).orElseThrow());m.addAttribute("entries",entries.findByCompetitionIdOrderByCreatedAtDesc(id));return "admin/marketing-competition-entries";}
 @ModelAttribute("whatsappLink")
 public String whatsappLink(){String digits=whatsappNumber==null?"":whatsappNumber.replaceAll("[^0-9]","");if(digits.isBlank())return "";return "https://wa.me/"+digits+"?text="+java.net.URLEncoder.encode(whatsappMessage,java.nio.charset.StandardCharsets.UTF_8);}
}
