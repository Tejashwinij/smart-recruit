package com.resume.service;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
import com.resume.repo.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor @Transactional
public class RecruitService {
  private final JobRepo jobs; private final ApplicationRepo apps; private final ScreeningResultRepo results;
  private final ResumeRepo resumes; private final RecruitmentRoundRepo rounds;
  @Value("${app.score.skill-weight}") private double skillWeight;
  @Value("${app.score.experience-weight}") private double expWeight;
  public record JobForm(String title,String location,String description,String qualifications,int minExperience,String skills,boolean published){}

  public List<Map<String,Object>> search(String q){
    String k=q.toLowerCase().trim();
    return jobs.findByPublishedTrue().stream().map(this::view)
      .filter(m->(m.get("title")+" "+m.get("location")+" "+m.get("skills")).toLowerCase().contains(k)).toList();
  }
  public List<Map<String,Object>> myJobs(User u){ return jobs.findByRecruiter(u).stream().map(this::view).toList(); }
  public void saveJob(User u,Long id,JobForm f){
    if(f.title()==null||f.title().isBlank()||f.skills()==null||f.skills().isBlank()) throw error(HttpStatus.BAD_REQUEST,"Title and skills are required");
    Job j=id==null?new Job():jobs.findById(id).filter(x->x.getRecruiter().getId().equals(u.getId())).orElseThrow(this::missing);
    j.setRecruiter(u); j.setTitle(f.title()); j.setLocation(f.location()); j.setDescription(f.description());
    j.setQualifications(f.qualifications()); j.setMinExperience(Math.max(0,f.minExperience())); j.setPublished(f.published());
    j.getSkills().clear();
    Arrays.stream(f.skills().toLowerCase().split(",")).map(String::trim).filter(s->!s.isEmpty()).distinct().forEach(n->{
      RequiredSkill s=new RequiredSkill(); s.setJob(j); s.setName(n); j.getSkills().add(s); });
    jobs.save(j);
  }
  public void apply(User u,Long jobId){
    Job j=jobs.findById(jobId).filter(Job::isPublished).orElseThrow(this::missing);
    if(apps.existsByJobAndCandidate(j,u)) throw error(HttpStatus.CONFLICT,"You already applied for this job");
    Resume r=resumes.findTopByCandidateOrderByIdDesc(u).orElseThrow(()->error(HttpStatus.BAD_REQUEST,"Upload a resume first"));
    Application a=new Application(); a.setJob(j); a.setCandidate(u); a.setResume(r); apps.save(a);
    List<String> required=j.getSkills().stream().map(RequiredSkill::getName).toList();
    // Re-check the stored skills; skills added to jobs after upload require a fresh upload
    var m=com.resume.service.Matcher.match(required,r.getSkills().stream().map(ExtractedSkill::getName).toList());
    double exp=j.getMinExperience()==0?100:Math.min(100,r.getExperience()*100/j.getMinExperience());
    double total=(m.skillPercent()*skillWeight+exp*expWeight)/(skillWeight+expWeight);
    ScreeningResult s=new ScreeningResult(); s.setApplication(a); s.setScore(Math.round(total*100)/100.0);
    s.setMatched(String.join(", ",m.matched())); s.setMissing(String.join(", ",m.missing())); results.save(s);
    record(a,"Application received");
  }
  public List<Map<String,Object>> applications(User u){
    var list=u.getRole()==Role.RECRUITER?apps.findByJobRecruiter(u):apps.findByCandidate(u);
    return list.stream().map(a->row(a,u)).sorted(Comparator.comparingDouble((Map<String,Object> m)->(double)m.getOrDefault("score",0.0)).reversed()).toList();
  }
  public void updateStatus(User u,Long id,Status status,String notes){
    Application a=owned(u,id); a.setStatus(status); record(a,notes);
  }
  public Resume resumeFor(User u,Long id){ return owned(u,id).getResume(); }
  private Application owned(User u,Long id){ return apps.findById(id).filter(a->a.getJob().getRecruiter().getId().equals(u.getId())).orElseThrow(this::missing); }
  private void record(Application a,String notes){ RecruitmentRound x=new RecruitmentRound(); x.setApplication(a); x.setStage(a.getStatus()); x.setNotes(notes); rounds.save(x); }
  private Map<String,Object> view(Job j){
    Map<String,Object> m=new LinkedHashMap<>();
    m.put("id",j.getId()); m.put("title",j.getTitle()); m.put("location",j.getLocation()); m.put("description",j.getDescription());
    m.put("qualifications",j.getQualifications()); m.put("minExperience",j.getMinExperience()); m.put("published",j.isPublished());
    m.put("skills",String.join(", ",j.getSkills().stream().map(RequiredSkill::getName).toList())); return m;
  }
  private Map<String,Object> row(Application a,User viewer){
    Map<String,Object> m=new LinkedHashMap<>();
    m.put("id",a.getId()); m.put("job",a.getJob().getTitle()); m.put("candidate",a.getCandidate().getName()); m.put("status",a.getStatus());
    m.put("history",rounds.findByApplicationOrderById(a).stream().map(x->x.getStage()+(x.getNotes()==null||x.getNotes().isBlank()?"":": "+x.getNotes())).toList());
    if(viewer.getRole()==Role.RECRUITER) results.findByApplication(a).ifPresent(s->{
      Resume r=a.getResume(); m.put("score",s.getScore()); m.put("matched",s.getMatched()); m.put("missing",s.getMissing());
      m.put("contact",r.getEmail()+" "+r.getPhone()); m.put("education",r.getEducation()); m.put("experience",r.getExperience()); });
    return m;
  }
  private ResponseStatusException missing(){ return error(HttpStatus.NOT_FOUND,"Not found"); }
  private ResponseStatusException error(HttpStatus s,String m){ return new ResponseStatusException(s,m); }
}
