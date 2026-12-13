package com.asmj.marketplace.config;

import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorStatus;
import com.asmj.marketplace.repository.UserAccountRepository;
import com.asmj.marketplace.security.MarketplaceUserDetailsService;
import com.asmj.marketplace.mobile.security.MobileJwtAuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.function.Supplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.Customizer;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    DaoAuthenticationProvider authenticationProvider(
            MarketplaceUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider,
            UserAccountRepository users,
            MobileJwtAuthenticationFilter mobileJwtFilter) throws Exception {

        http.csrf(csrf -> csrf
                // Mobile endpoints authenticate with bearer JWTs, not browser sessions.
                // Keep CSRF protection enabled for all Thymeleaf/browser form submissions.
                .ignoringRequestMatchers("/api/mobile/**"))
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(mobileJwtFilter, UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                // Mobile authentication endpoints must be reachable before a JWT exists.
                // Do not permit /api/mobile/auth/me or other protected mobile resources here.
                .requestMatchers(org.springframework.http.HttpMethod.POST,
                        "/api/mobile/auth/login", "/api/mobile/auth/register").permitAll()
                .requestMatchers("/", "/tutor-workspace", "/login", "/register", "/register/**", "/terms",
                        "/css/**", "/js/**", "/images/**", "/error").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/tutor-connect/tutors").permitAll()
                .requestMatchers("/api/mobile/tutor-connect/**").hasAnyRole("CUSTOMER", "PARENT")
                .requestMatchers("/tutor-connect/teacher/students", "/tutor-connect/teacher/students/**").hasRole("TEACHER")
                .requestMatchers("/tutor-connect/students", "/tutor-connect/students/**").hasAnyRole("CUSTOMER", "PARENT")
                .requestMatchers("/tutor-connect/enquiries", "/tutor-connect/enquiries/**", "/tutor-connect/billing", "/tutor-connect/billing/**", "/tutor-connect/agreements/**", "/tutor-connect/classroom", "/tutor-connect/classroom/**", "/tutor-connect/safety", "/tutor-connect/safety/**").hasAnyRole("CUSTOMER", "TEACHER", "PARENT", "STUDENT")
                .requestMatchers("/admin/tutor-workspace/**", "/admin/tutor-connect/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/admin/**").denyAll()
                .requestMatchers("/products", "/products/**", "/product/**", "/shops", "/shops/**", "/cart/**", "/cart", "/checkout/**", "/rentals/**", "/vendor/**", "/marketplace", "/marketplace/**", "/services", "/services/**", "/events", "/courses", "/jobs", "/jobs/**", "/employer/**", "/classifieds", "/classifieds/**", "/businesses", "/businesses/**", "/ads", "/ads/**", "/advertising/**", "/wholesale", "/wholesale/**", "/freelancers", "/freelancers/**", "/delivery", "/delivery/**", "/emergency", "/emergency/**", "/customer/**", "/orders/**", "/my-marketplace-listings/**", "/my-community-listings/**").denyAll()
                .requestMatchers("/emergency/requests", "/emergency/requests/**").hasRole("CUSTOMER")
                .requestMatchers("/emergency/providers/**").hasRole("VENDOR")
                .requestMatchers("/my-approval-requests", "/my-approval-requests/**").authenticated()
                .requestMatchers("/community-listings/save", "/businesses/**", "/classifieds/**", "/my-community-listings").authenticated()
                .requestMatchers("/marketplace/new/**", "/marketplace/save", "/marketplace/*/request", "/marketplace/*/edit", "/marketplace/*/delete", "/my-marketplace-listings", "/my-marketplace-listings/**", "/marketplace-extension-requests").authenticated()
                .requestMatchers("/jobs/*/apply", "/candidate/job-applications").hasRole("CUSTOMER")
                .requestMatchers("/employer/**").authenticated()
                .requestMatchers("/services/*/book", "/customer/service-bookings/**").hasRole("CUSTOMER")
                .requestMatchers("/service-provider/**", "/provider/services/**").authenticated()
                .requestMatchers("/api/mobile/rentals/customer/**").hasRole("CUSTOMER")
                .requestMatchers("/api/mobile/rentals/driver/**").hasRole("DRIVER")
                .requestMatchers("/api/mobile/rentals/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/mobile/rentals/vendor/**").access((Supplier<Authentication> authentication, RequestAuthorizationContext context) -> { Authentication current=authentication.get(); if(current==null||!current.isAuthenticated()) return new AuthorizationDecision(false); UserAccount account=users.findByEmailIgnoreCase(current.getName()).orElse(null); return new AuthorizationDecision(account!=null && account.isEnabled() && account.getRole()==com.asmj.marketplace.model.Role.ROLE_VENDOR && account.getVendorStatus()==VendorStatus.APPROVED); })
                .requestMatchers("/rentals/*/book", "/customer/rentals", "/customer/rentals/**", "/api/rentals/**").hasRole("CUSTOMER")
                .requestMatchers("/checkout", "/customer/**", "/coupon/apply", "/coupon/remove", "/api/delivery/**").hasRole("CUSTOMER")
                .requestMatchers("/vendor/marketplace-requests/**").hasRole("VENDOR")
                .requestMatchers("/vendor/rentals", "/vendor/rentals/**").access((Supplier<Authentication> authentication, RequestAuthorizationContext context) -> { Authentication current=authentication.get(); if(current==null||!current.isAuthenticated()) return new AuthorizationDecision(false); UserAccount account=users.findByEmailIgnoreCase(current.getName()).orElse(null); return new AuthorizationDecision(account!=null && account.getRole()==com.asmj.marketplace.model.Role.ROLE_VENDOR && account.getVendorStatus()==VendorStatus.APPROVED && account.isEnabled()); })
                .requestMatchers("/vendor/orders", "/vendor/orders/**").access((Supplier<Authentication> authentication, RequestAuthorizationContext context) -> { Authentication current=authentication.get(); if(current==null||!current.isAuthenticated()) return new AuthorizationDecision(false); UserAccount account=users.findByEmailIgnoreCase(current.getName()).orElse(null); return new AuthorizationDecision(account!=null && account.isEnabled() && account.getRole()==com.asmj.marketplace.model.Role.ROLE_VENDOR && account.getVendorStatus()==VendorStatus.APPROVED); })
                .requestMatchers("/vendor/pending", "/vendor/application-chat").hasRole("VENDOR")
                .requestMatchers("/vendor/**").access((Supplier<Authentication> authentication,
                                                         RequestAuthorizationContext context) -> {
                    Authentication current = authentication.get();
                    if (current == null || !current.isAuthenticated()
                            || current.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_VENDOR"))) {
                        return new AuthorizationDecision(false);
                    }
                    UserAccount account = users.findByEmailIgnoreCase(current.getName()).orElse(null);
                    return new AuthorizationDecision(account != null
                            && account.isEnabled()
                            && account.getVendorStatus() == VendorStatus.APPROVED);
                })
                .requestMatchers("/customer/**", "/my-enquiries").hasRole("CUSTOMER")
                .requestMatchers("/orders/**").access((Supplier<Authentication> authentication, RequestAuthorizationContext context) -> {
                    Authentication current=authentication.get(); if(current==null||!current.isAuthenticated()) return new AuthorizationDecision(false);
                    UserAccount account=users.findByEmailIgnoreCase(current.getName()).orElse(null);
                    return new AuthorizationDecision(account!=null && account.isEnabled() && (account.getRole()==com.asmj.marketplace.model.Role.ROLE_ADMIN || account.getRole()==com.asmj.marketplace.model.Role.ROLE_CUSTOMER || (account.getRole()==com.asmj.marketplace.model.Role.ROLE_VENDOR && account.getVendorStatus()==VendorStatus.APPROVED)));
                })
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/tutor-workspace/dashboard", true)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
            .exceptionHandling(ex -> ex
                // Never redirect mobile API clients to the HTML login page.
                .defaultAuthenticationEntryPointFor(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                    new AntPathRequestMatcher("/api/mobile/**"))
                .accessDeniedPage("/access-denied"));

        http.sessionManagement(session -> session.sessionFixation(fixation -> fixation.migrateSession()));
        http.headers(headers -> headers
            .contentTypeOptions(Customizer.withDefaults())
            .frameOptions(frame -> frame.deny())
            .referrerPolicy(referrer -> referrer.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            .permissionsPolicy(permissions -> permissions.policy("camera=(), microphone=(), geolocation=(self), payment=()")));

        // Configure HSTS and CSP independently; each header configurer has its own return type.
        http.headers(headers -> headers
            .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000)));
        http.headers(headers -> headers
            .contentSecurityPolicy(csp -> csp
                .policyDirectives("default-src 'self'; base-uri 'self'; object-src 'none'; frame-ancestors 'none'; form-action 'self' https:; upgrade-insecure-requests")
                .reportOnly()));
        return http.build();
    }
}
