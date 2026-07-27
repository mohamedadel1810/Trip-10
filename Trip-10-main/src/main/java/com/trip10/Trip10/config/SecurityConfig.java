package com.trip10.Trip10.config;

import com.trip10.Trip10.exception.RestAccessDeniedHandler;
import com.trip10.Trip10.exception.RestAuthenticationEntryPoint;
import com.trip10.Trip10.jwt.JwtAuthenticationFilter;
import com.trip10.Trip10.logging.ApiLoggingFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ApiLoggingFilter apiLoggingFilter;
    private final AdminDetailsService adminDetailsService;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;



    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }


    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/driver").permitAll()
                        .requestMatchers("/api/driver/login", "/api/driver/otp/send", "/api/driver/phone/verify").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/customer/add").permitAll()
                        .requestMatchers("/api/customer/login", "/api/customer/otp/send", "/api/customer/phone/verify").permitAll()
                        .requestMatchers("/api/admin/driver/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/admin/customer/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/admin/managedLocation/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/admin/locationCategory/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/api/customer/child/**").hasAuthority("ROLE_CUSTOMER")
                        .requestMatchers("/api/customer/scheduledChildTrip/**").hasAuthority("ROLE_CUSTOMER")
                        .requestMatchers("/api/customer/location/**").hasAuthority("ROLE_CUSTOMER")
                        // Raw request/response logs contain other users' PII and
                        // tokens — must never be readable by drivers/customers.
                        .requestMatchers("/api/logs/**").hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(apiLoggingFilter,
                        JwtAuthenticationFilter.class);

        return http.build();
    }
    }



