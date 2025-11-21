package com.example.music_player_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.example.music_player_backend")
public class MusicPlayerBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MusicPlayerBackendApplication.class, args);
    }
}
