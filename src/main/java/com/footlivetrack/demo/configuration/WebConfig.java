package com.footlivetrack.demo.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // Allows all endpoints
                .allowedOrigins("http://localhost:3000")  //frontend url
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")  //HTTP methods for the moment
                .allowedHeaders("*")
                .allowCredentials(true);  // for cookies login etc...
    }
}
