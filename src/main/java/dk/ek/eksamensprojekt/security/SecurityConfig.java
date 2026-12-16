package dk.ek.eksamensprojekt.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(CsrfConfigurer::spa)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error", "/api/login", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/members").hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/members/children").hasRole("PARENT")
                        .requestMatchers(HttpMethod.POST, "/api/members/children").hasRole("PARENT")
                        .requestMatchers(HttpMethod.GET, "/api/members/*").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/events").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/events").hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/events/*").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/teams").hasAnyRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/teams").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/members/*/gradings").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/members/*/gradings").hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/teams/*").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers(HttpMethod.GET, "/api/teams/*/instructor-candidates").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/teams/*/available-members").hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers(HttpMethod.POST, "/api/teams/*/members").hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/teams/*/members/*").hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/teams/*/instructors").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/teams/*/instructors/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/events/*/registrations").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/events/*/registrations/*").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/events/*/participants").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/events/*/my-registrations").hasAnyRole("MEMBER", "PARENT", "INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/checkin/**").hasRole("TABLET")
                        .requestMatchers(HttpMethod.POST, "/api/checkin/**").hasRole("TABLET")
                        // plads til nye endpoints
                        .anyRequest().denyAll())
                .formLogin(form -> form
                        .loginProcessingUrl("/api/login")
                        .usernameParameter("email")
                        .successHandler((req, res, auth) -> res.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((req, res, ex) -> res.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(logout -> logout
                        .logoutUrl("/api/logout")
                        .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpStatus.NO_CONTENT.value())))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}