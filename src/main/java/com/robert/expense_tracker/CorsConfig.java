package com.robert.expense_tracker;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(
                        // Local dev — Vite falls back to 5174/5175 when 5173 is taken
                        "http://localhost:5173",
                        "http://localhost:5174",
                        "http://localhost:5175",
                        // Deployed frontend (production + Vercel preview deployments,
                        // which all share the "expense-tracker-frontend-" prefix)
                        "https://expense-tracker-frontend-*.vercel.app"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*");
    }
}