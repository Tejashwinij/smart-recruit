package com.resume.config;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
import com.resume.repo.UserRepo;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.*;
@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder encoder(){ return new BCryptPasswordEncoder(); }
  @Bean UserDetailsService users(UserRepo repo){ return email->repo.findByEmail(email.toLowerCase())
    .map(u->org.springframework.security.core.userdetails.User.withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRole().name()).build())
    .orElseThrow(()->new UsernameNotFoundException("Unknown user")); }
  @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(a->a.requestMatchers("/","/index.html","/app.js","/api/csrf","/api/register","/error").permitAll()
        .requestMatchers("/api/recruiter/**").hasRole("RECRUITER").requestMatchers("/api/candidate/**").hasRole("CANDIDATE").anyRequest().authenticated())
      .csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
      .formLogin(f->f.loginProcessingUrl("/api/login").successHandler((q,s,x)->s.setStatus(200)).failureHandler((q,s,x)->s.setStatus(401)))
      .logout(l->l.logoutUrl("/api/logout").logoutSuccessHandler((q,s,x)->s.setStatus(200)))
      .exceptionHandling(x->x.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))).build();
  }
}
