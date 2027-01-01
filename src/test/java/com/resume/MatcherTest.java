package com.resume;
import com.resume.service.Matcher;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class MatcherTest {
  @Test void fiveOfSix(){
    var r=Matcher.match(List.of("java","spring boot","mysql","html","css","rest api"),List.of("java","mysql","html","css","rest api"));
    assertEquals(83.33,r.skillPercent()); assertEquals(List.of("spring boot"),r.missing());
  }
  @Test void wholeWordsOnly(){ assertFalse(Matcher.has("JavaScript developer","java")); assertTrue(Matcher.has("Built RESTful APIs","rest api")); }
}
