package com.example.RevivePro.RevivePro.config; // Use your actual package name

import com.example.RevivePro.RevivePro.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, PasswordEncoder passwordEncoder) {
        this.customUserDetailsService = customUserDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(withDefaults()) // <-- FIX #1: APPLY YOUR CORS CONFIGURATION
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        // --- FIX #2: RULE ORDER REVERSED (SPECIFIC & SECURE RULES FIRST) ---

                        // SECURE ADMIN ENDPOINT
                        .requestMatchers("/api/hospitals", "/api/hospitals/add").hasRole("HOSPITAL_ADMIN")
                        .requestMatchers("/api/hospitals/register").hasRole("HOSPITAL_ADMIN")
                        .requestMatchers("/api/hospitals/my-hospital").hasRole("HOSPITAL_ADMIN")
                        .requestMatchers("/api/hospitals/*/ambulance-count").hasRole("HOSPITAL_ADMIN")

                        // PUBLIC API ENDPOINTS
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/hospitals/nearest").permitAll()

                        // PUBLIC FRONTEND & H2 CONSOLE
                        .requestMatchers("/", "/login.html", "/register.html", "/finder.html", "/h2-console/**").permitAll()

                        // ALL OTHER REQUESTS MUST BE AUTHENTICATED
                        .anyRequest().authenticated()
                )
                .headers(header -> header
                        .frameOptions(frameOptions -> frameOptions.disable())
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .httpBasic(withDefaults()); // <-- FIX #3: ENABLE HTTP BASIC AUTH PROPERLY FOR YOUR LOGIN

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(customUserDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(authenticationProvider);
    }
}