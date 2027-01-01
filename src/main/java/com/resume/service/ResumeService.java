package com.resume.service;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
import com.resume.repo.*;
import java.io.*;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class ResumeService {
  private final ResumeRepo resumes; private final JobRepo jobs;
  @Value("${app.skills}") private List<String> dictionary;
  public Resume save(User user,MultipartFile file){
    String name=Objects.requireNonNullElse(file.getOriginalFilename(),"").replaceAll("[^\\w. -]","_");
    try {
      byte[] bytes=file.getBytes(); String text=extract(name.toLowerCase(),bytes);
      if(text.isBlank()) throw bad("No readable text found (scanned images are not supported)");
      Resume r=new Resume(); r.setCandidate(user); r.setFileName(name); r.setContent(bytes);
      r.setEmail(first(text,"[\\w.+-]+@[\\w-]+\\.[\\w.]+")); r.setPhone(first(text,"\\+?\\d[\\d -]{8,13}\\d"));
      String years=first(text,"(?i)\\d+(\\.\\d+)?(?=\\+?\\s*(years|yrs))");
      r.setExperience(years.isEmpty()?0:Double.parseDouble(years));
      String edu=String.join("; ",text.lines().filter(l->l.matches("(?i).*\\b(b\\.?tech|m\\.?tech|b\\.e|bachelor|master|bca|mca|b\\.?sc|mba|diploma)\\b.*")).limit(5).toList());
      r.setEducation(edu.substring(0,Math.min(edu.length(),2000)));
      Set<String> vocabulary=new LinkedHashSet<>(dictionary);
      jobs.findAll().forEach(j->j.getSkills().forEach(s->vocabulary.add(s.getName())));
      for(String skill:vocabulary) if(Matcher.has(text,skill)){ ExtractedSkill s=new ExtractedSkill(); s.setResume(r); s.setName(skill); r.getSkills().add(s); }
      return resumes.save(r);
    } catch(IOException|IllegalArgumentException ex){ throw bad("Could not read this file"); }
  }
  private String extract(String name,byte[] bytes) throws IOException {
    if(name.endsWith(".pdf")) try(var d=Loader.loadPDF(bytes)){ return new PDFTextStripper().getText(d); }
    if(name.endsWith(".docx")) try(var x=new XWPFWordExtractor(new XWPFDocument(new ByteArrayInputStream(bytes)))){ return x.getText(); }
    throw bad("Only PDF or DOCX files are accepted");
  }
  private static String first(String text,String regex){ var m=Pattern.compile(regex).matcher(text); return m.find()?m.group():""; }
  private static ResponseStatusException bad(String m){ return new ResponseStatusException(HttpStatus.BAD_REQUEST,m); }
}
