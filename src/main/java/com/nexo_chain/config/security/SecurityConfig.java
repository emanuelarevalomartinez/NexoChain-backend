package com.nexo_chain.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthEntryPoint jwtAuthEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;


    public SecurityConfig(JwtAuthEntryPoint jwtAuthEntryPoint, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthEntryPoint = jwtAuthEntryPoint;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/login",
                                "/auth/register",
                                "/auth/refresh",
                                "/auth/register-company",
                                "/swagger-ui/**",
                                "/api-docs/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/products/{id}/image", "/lots/{id}/image",
                                "/categories/{id}/image", "/users/{id}/image", "/companies/{id}/image")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/users/{id}/image", "/companies/{id}/image")
                        .permitAll()
                        .requestMatchers("/auth/me")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers(HttpMethod.GET, "/users/search")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/users/{id}")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers( "/users/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/companies/search")
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/companies/{id}/users")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/companies/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/products/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/products/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/categories/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/categories/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/lots/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/lots/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/boxes/**", "/pallets/**", "/pallet-boxes/**", "/box-lots/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/boxes/**", "/pallets/**", "/pallet-boxes/**", "/box-lots/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/inventory/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/inventory/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/product-components/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/product-components/**")
                        .hasAnyRole("SUPER_ADMIN","ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.GET, "/shipments/**", "/receipts/**", "/transformations/**",
                                "/incidents/**", "/traceability/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/shipments/**", "/receipts/**", "/transformations/**", "/incidents/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.POST, "/reminders/generate")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/reminders/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN", "MANAGER", "OPERATOR")
                        .requestMatchers("/metrics/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers("/audit-logs/**")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/seed/admin")
                        .permitAll()
                        .requestMatchers("/seed/**")
                        .hasRole("SUPER_ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(e ->
                        e.authenticationEntryPoint(jwtAuthEntryPoint))
                .build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
