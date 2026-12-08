package com.deliveryapp.backend.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Ruta física donde se guardan las fotos (ej. carpeta "uploads" en la raíz del proyecto)
        Path uploadDir = Paths.get("uploads");
        String uploadPath = uploadDir.toFile().getAbsolutePath();

        // Todo lo que llegue a /assets/** se busca en esa carpeta física
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}
