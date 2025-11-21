package com.example.music_player_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // audio files
        registry.addResourceHandler("/songs/**")
                .addResourceLocations("file:uploads/");

        // artist images  (uploads/artists/<file>)
        registry.addResourceHandler("/artists/**")
                .addResourceLocations("file:uploads/artists/");
    }
}
