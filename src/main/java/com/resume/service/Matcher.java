package com.resume.service;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
import java.util.regex.*;
/** Transparent keyword matching (not AI). Pure Java, so it is easy to unit test. */
public final class Matcher {
  private static final Map<String,List<String>> ALIASES=Map.of("rest api",List.of("rest apis","restful api","restful apis"),"spring boot",List.of("springboot"),"javascript",List.of("js"));
  public record Result(List<String> matched,List<String> missing,double skillPercent){}
  /** Whole-word search, so "java" does not match "javascript". */
  public static boolean has(String text,String skill){
    String t=text.toLowerCase().replaceAll("\\s+"," ");
    List<String> names=new ArrayList<>(ALIASES.getOrDefault(skill,List.of())); names.add(skill);
    return names.stream().anyMatch(n->Pattern.compile("(?<![a-z0-9+#])"+Pattern.quote(n)+"(?![a-z0-9+#])").matcher(t).find());
  }
  public static Result match(Collection<String> required,Collection<String> found){
    List<String> yes=required.stream().filter(found::contains).toList();
    List<String> no=required.stream().filter(s->!found.contains(s)).toList();
    double pct=required.isEmpty()?0:Math.round(yes.size()*10000.0/required.size())/100.0;
    return new Result(yes,no,pct);
  }
}
