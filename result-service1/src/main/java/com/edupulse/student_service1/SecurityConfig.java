package com.edupulse.student_service1;

import org.springframework.http.HttpMethod;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth
            		.requestMatchers("/actuator/info", "/actuator/health").permitAll()

                // =========================
                // STUDENT-SPECIFIC RESULTS
                // =========================
                .requestMatchers("/results/student/**")
                .hasAnyRole("ADMIN", "FACULTY", "STUDENT")


                // STUDENT can GET individual result
                .requestMatchers(
                        HttpMethod.GET,
                        "/results/*"
                )
                .hasAnyRole("ADMIN", "FACULTY", "STUDENT")


                // =========================
                // ALL OTHER RESULT OPERATIONS
                // =========================
                .requestMatchers("/results/**")
                .hasAnyRole("ADMIN", "FACULTY")


                // =========================
                // EVERYTHING ELSE
                // =========================
                .anyRequest()
                .authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }
}