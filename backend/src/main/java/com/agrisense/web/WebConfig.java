package com.agrisense.web;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.frontend-origin}") String origin;
    @Override public void addCorsMappings(CorsRegistry registry){
        registry.addMapping("/api/**").allowedOrigins(origin).allowedMethods("GET","POST","PUT","DELETE","OPTIONS").allowedHeaders("Content-Type","X-Demo-User");
    }
}
