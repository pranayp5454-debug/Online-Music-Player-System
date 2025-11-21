package com.example.music_player_backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.music_player_backend.model.Playlist;
import com.example.music_player_backend.model.Song;
import com.example.music_player_backend.repository.PlaylistRepository;
import com.example.music_player_backend.repository.SongRepository;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;

    public PlaylistController(PlaylistRepository playlistRepository,
                              SongRepository songRepository) {
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
    }

    // GET /api/playlists?username=user123
    @GetMapping
    public List<Playlist> getPlaylists(@RequestParam String username) {
        return playlistRepository.findByUsername(username);
    }

    // POST /api/playlists  { "name": "Chill", "username": "user123" }
    @PostMapping
    public ResponseEntity<Playlist> createPlaylist(@RequestBody Playlist request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getUsername() == null || request.getUsername().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Playlist p = new Playlist(request.getName(), request.getUsername());
        return ResponseEntity.ok(playlistRepository.save(p));
    }

    // PATCH /api/playlists/{id}  { "name": "New name" }
    @PatchMapping("/{id}")
    public ResponseEntity<Playlist> renamePlaylist(@PathVariable Long id,
                                                   @RequestBody Playlist body) {
        return playlistRepository.findById(id)
                .map(p -> {
                    p.setName(body.getName());
                    return ResponseEntity.ok(playlistRepository.save(p));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST /api/playlists/{playlistId}/songs/{songId}
    @PostMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<?> addSongToPlaylist(@PathVariable Long playlistId,
                                               @PathVariable Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElse(null);
        Song song = songRepository.findById(songId).orElse(null);
        if (playlist == null || song == null) {
            return ResponseEntity.notFound().build();
        }
        playlist.getSongs().add(song);
        playlistRepository.save(playlist);
        return ResponseEntity.ok().build();
    }

    // NEW: GET /api/playlists/{playlistId}/songs  → for filtering
    @GetMapping("/{playlistId}/songs")
    public ResponseEntity<List<Song>> getSongsForPlaylist(@PathVariable Long playlistId) {
        return playlistRepository.findById(playlistId)
                .map(p -> ResponseEntity.ok(List.copyOf(p.getSongs())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
