package io.muzoo.ssc.gaugeit.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .authorizeHttpRequests(authorize -> authorize
                // This legacy route itself returns fixed 403; never returns data.
                .requestMatchers("/api/v1/contract", "/api/v1/snapshots",
                    "/api/v1/auth/csrf", "/api/v1/auth/register", "/api/v1/auth/login",
                    "/actuator/health", "/actuator/health/**", "/error").permitAll()
                .anyRequest().authenticated())
            .formLogin(Customizer.withDefaults())
            .logout(logout -> logout.invalidateHttpSession(true)
                .clearAuthentication(true).deleteCookies("JSESSIONID"))
            .csrf(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionFixation(fixation -> fixation.changeSessionId()))
            .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                request -> request.getRequestURI().startsWith("/api/")))
            .addFilterBefore(new RequestSizeFilter(1_048_576L), CsrfFilter.class)
            .addFilterAfter(new AnalyticsBudgetFilter(60, 65_536), AuthorizationFilter.class)
            .build();
    }
}
