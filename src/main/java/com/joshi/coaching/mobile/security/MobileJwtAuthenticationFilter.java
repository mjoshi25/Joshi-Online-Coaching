package com.joshi.coaching.mobile.security;

import jakarta.servlet.FilterChain; import jakarta.servlet.ServletException; import jakarta.servlet.http.HttpServletRequest; import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class MobileJwtAuthenticationFilter extends OncePerRequestFilter {
 private final MobileJwtService jwt; private final UserDetailsService users;
 public MobileJwtAuthenticationFilter(MobileJwtService jwt,UserDetailsService users){this.jwt=jwt;this.users=users;}
 @Override protected boolean shouldNotFilter(HttpServletRequest request){return !request.getRequestURI().startsWith(request.getContextPath()+"/api/mobile/");}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
  String header=request.getHeader("Authorization");
  if(header!=null&&header.startsWith("Bearer ")&&SecurityContextHolder.getContext().getAuthentication()==null){
   String token=header.substring(7);
   try{if(jwt.isValid(token)){String email=jwt.getSubject(token);UserDetails user=users.loadUserByUsername(email);if(user.isEnabled()&&user.isAccountNonLocked()){UsernamePasswordAuthenticationToken auth=new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));SecurityContextHolder.getContext().setAuthentication(auth);}}}catch(RuntimeException ignored){SecurityContextHolder.clearContext();}
  }
  chain.doFilter(request,response);
 }
}
