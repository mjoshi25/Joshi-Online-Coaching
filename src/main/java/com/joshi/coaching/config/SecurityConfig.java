package com.joshi.coaching.config;

import com.joshi.coaching.security.CoachingUserDetailsService;
import com.joshi.coaching.mobile.security.MobileJwtAuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean DaoAuthenticationProvider authenticationProvider(CoachingUserDetailsService users, PasswordEncoder encoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(users); provider.setPasswordEncoder(encoder); return provider;
    }

    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http, DaoAuthenticationProvider provider, MobileJwtAuthenticationFilter mobileJwtFilter) throws Exception {
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/mobile/**"))
            .authenticationProvider(provider)
            .addFilterBefore(mobileJwtFilter, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/register/**", "/terms", "/favicon.*", "/manifest.webmanifest", "/css/**", "/js/**", "/images/**", "/webjars/**", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/learn/**", "/competitions", "/sitemap.xml", "/robots.txt").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/mobile/auth/login", "/api/mobile/auth/register").permitAll()
                .requestMatchers("/api/mobile/auth/me", "/api/mobile/tutor-connect/**").authenticated()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/tutor-connect/tutors", "/tutor-connect/classes", "/tutor-connect/teachers/**").permitAll()
                // Parent/tutor workflows are not admin workflows. Keep administrators
                // on the dedicated coaching administration routes.
                .requestMatchers("/tutor-connect/**").hasAnyRole("CUSTOMER", "TEACHER")
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
                .usernameParameter("email").passwordParameter("password").defaultSuccessUrl("/dashboard", true).permitAll())
            .exceptionHandling(ex -> ex.accessDeniedHandler((request, response, denied) -> {
                Authentication current = SecurityContextHolder.getContext().getAuthentication();
                boolean admin = current != null && current.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
                if (admin) {
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard?accessDenied");
                } else {
                    response.sendError(403);
                }
            }))
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
