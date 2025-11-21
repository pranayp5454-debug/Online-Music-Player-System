package com.example.music_player_backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.music_player_backend.model.Song;
import com.example.music_player_backend.repository.SongRepository;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongRepository songRepository;

    public SongController(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    // GET /api/songs  → list all songs
    @GetMapping
    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    // POST /api/songs  → add new song
    @PostMapping
    public ResponseEntity<Song> addSong(@RequestBody Song song) {
        if (song.getTitle() == null || song.getTitle().isBlank()
                || song.getArtist() == null || song.getArtist().isBlank()
                || song.getUrl() == null || song.getUrl().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Song saved = songRepository.save(song);
        return ResponseEntity.ok(saved);
    }

    // DELETE /api/songs/{id} → delete song
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(@PathVariable Long id) {
        if (!songRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        songRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // add this inside SongController class
    @GetMapping("/test")
    public String test() {
        return "songs-controller-alive";
    }

    // POST /api/songs/upload  → upload file + create song row
    @PostMapping("/upload")
    public ResponseEntity<?> uploadSong(@RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam("artist") String artist) {
        if (file.isEmpty() || title.isBlank() || artist.isBlank()) {
            return ResponseEntity.badRequest().body("All fields are required");
        }

        try {
            // 1. Ensure uploads folder exists
            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 2. Build a safe filename
            String originalName = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + (originalName != null ? originalName : "song.mp3");
            Path target = uploadDir.resolve(fileName);

            // 3. Save file to disk
            Files.copy(file.getInputStream(), target);

            // 4. Save Song in DB with URL pointing to this file
            String url = "/songs/" + fileName;  // this matches StaticResourceConfig

            Song song = new Song(title, artist, url);
            Song saved = songRepository.save(song);

            return ResponseEntity.ok(saved);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to upload file");
        }
    }

}
