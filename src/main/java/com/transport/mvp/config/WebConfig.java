package com.transport.mvp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration.
 * Configures CORS for frontend access and static resource serving for uploaded files.
 */
@Configuration
@Slf4j
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.dir:./uploads/licenses}")
    private String uploadDir;

    @Value("${app.upload.serve-path:/uploads/**}")
    private String servePath;

    /**
     * Enables CORS for the React frontend running on localhost:3000.
     * Allows all common HTTP methods and headers.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);

        log.info("CORS enabled for http://localhost:3000");
    }

    /**
     * Serves uploaded license files from the local filesystem.
     * Files at ./uploads/licenses/ are served at /uploads/licenses/**
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ensure path ends with slash for Spring resource resolution
        String resourceLocation = "file:" + uploadDir.replace("\\", "/");
        if (!resourceLocation.endsWith("/")) {
            resourceLocation += "/";
        }

        registry.addResourceHandler("/uploads/licenses/**")
                .addResourceLocations(resourceLocation)
                .setCachePeriod(3600);

        log.info("Serving uploaded files from: {} at /uploads/licenses/**", uploadDir);
    }
}
