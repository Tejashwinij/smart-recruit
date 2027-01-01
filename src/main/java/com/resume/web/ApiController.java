package com.resume.web;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
import com.resume.repo.*;
import com.resume.service.*;
import java.security.Principal;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class ApiController {
  private final UserRepo users; private final CandidateProfileRepo candidates; private final RecruiterProfileRepo recruiters;
  private final PasswordEncoder encoder; private final RecruitService service; private final ResumeService resumeService;
  record Register(String name,String email,String password,Role role,String company){}
  record Profile(String phone,String location,String headline){}
  record StatusForm(Status status,String notes){}
  private User me(Principal p){ return users.findByEmail(p.getName()).orElseThrow(); }

  @GetMapping("/csrf") Map<String,String> csrf(CsrfToken t){ return Map.of("header",t.getHeaderName(),"token",t.getToken()); }
  @PostMapping("/register") @Transactional public void register(@RequestBody Register f){
    if(f.name()==null||f.name().isBlank()||f.email()==null||!f.email().contains("@")||f.password()==null||f.password().length()<8||f.role()==null)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter name, valid email, role and a password of 8+ characters");
    String email=f.email().trim().toLowerCase();
    if(users.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
    User u=new User(); u.setName(f.name()); u.setEmail(email); u.setPassword(encoder.encode(f.password())); u.setRole(f.role()); users.save(u);
    if(f.role()==Role.CANDIDATE){ CandidateProfile p=new CandidateProfile(); p.setUser(u); candidates.save(p); }
    else { RecruiterProfile p=new RecruiterProfile(); p.setUser(u); p.setCompany(f.company()); recruiters.save(p); }
  }
  @GetMapping("/me") Map<String,Object> who(Principal p){ User u=me(p); return Map.of("name",u.getName(),"role",u.getRole()); }
  @GetMapping("/jobs") List<Map<String,Object>> jobs(@RequestParam(defaultValue="") String q){ return service.search(q); }
  @GetMapping("/applications") List<Map<String,Object>> applications(Principal p){ return service.applications(me(p)); }

  @GetMapping("/candidate/profile") Profile profile(Principal p){ var c=candidates.findByUser(me(p)).orElseThrow(); return new Profile(c.getPhone(),c.getLocation(),c.getHeadline()); }
  @PutMapping("/candidate/profile") void profile(Principal p,@RequestBody Profile f){ var c=candidates.findByUser(me(p)).orElseThrow(); c.setPhone(f.phone()); c.setLocation(f.location()); c.setHeadline(f.headline()); candidates.save(c); }
  @PostMapping("/candidate/resume") Map<String,Object> upload(Principal p,@RequestParam MultipartFile file){
    Resume r=resumeService.save(me(p),file);
    return Map.of("skills",r.getSkills().stream().map(ExtractedSkill::getName).toList(),"experience",r.getExperience(),"education",r.getEducation());
  }
  @PostMapping("/candidate/apply/{id}") void apply(Principal p,@PathVariable Long id){ service.apply(me(p),id); }

  @GetMapping("/recruiter/jobs") List<Map<String,Object>> mine(Principal p){ return service.myJobs(me(p)); }
  @PostMapping("/recruiter/jobs") void create(Principal p,@RequestBody RecruitService.JobForm f){ service.saveJob(me(p),null,f); }
  @PutMapping("/recruiter/jobs/{id}") void edit(Principal p,@PathVariable Long id,@RequestBody RecruitService.JobForm f){ service.saveJob(me(p),id,f); }
  @PutMapping("/recruiter/applications/{id}") void status(Principal p,@PathVariable Long id,@RequestBody StatusForm f){ service.updateStatus(me(p),id,f.status(),f.notes()); }
  @GetMapping("/recruiter/applications/{id}/resume") ResponseEntity<byte[]> resume(Principal p,@PathVariable Long id){
    Resume r=service.resumeFor(me(p),id);
    return ResponseEntity.ok().header("Content-Disposition",ContentDisposition.attachment().filename(r.getFileName()).build().toString())
      .contentType(MediaType.APPLICATION_OCTET_STREAM).body(r.getContent());
  }
}
