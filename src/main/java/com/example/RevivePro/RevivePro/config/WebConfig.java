package com.example.RevivePro.RevivePro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig {

//    public void addCorsMapping(CorsRegistry registry){
//        registry.addMapping("/api/**") // Apply CORS to all API Endpoint
//                .allowedOrigins("http://localhost:3000","http://localhost:8080") // Allow request from your frontend development server
//                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // allow common HTTP method
//                .allowedHeaders("*") // allow all header
//                .allowCredentials(true); // allow sending cookies/authentication header
//    }

    @Bean
    public CorsFilter corsFilter(){
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowCredentials(true);

        config.addAllowedOrigin("http://localhost:3000");
        config.addAllowedOrigin("http://localhost:8080");
        config.addAllowedOrigin("null");

        config.addAllowedHeader("*");
        config.addAllowedMethod("*");

        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
