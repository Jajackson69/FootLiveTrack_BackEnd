package com.footlivetrack.demo.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {


    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // Allows all endpoints
                .allowedOrigins(frontendUrl)  //frontend url
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")  //HTTP methods for the moment
                .allowedHeaders("*")
                .allowCredentials(true);  // for cookies login etc...
    }
}
