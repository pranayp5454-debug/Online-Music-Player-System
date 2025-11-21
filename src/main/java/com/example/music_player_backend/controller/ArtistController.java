package com.example.music_player_backend.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.music_player_backend.model.Artist;
import com.example.music_player_backend.model.ArtistFollow;
import com.example.music_player_backend.model.Playlist;
import com.example.music_player_backend.model.Song;
import com.example.music_player_backend.repository.ArtistFollowRepository;
import com.example.music_player_backend.repository.ArtistRepository;
import com.example.music_player_backend.repository.PlaylistRepository;
import com.example.music_player_backend.repository.SongRepository;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    private final ArtistRepository artistRepository;
    private final ArtistFollowRepository followRepository;
    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;

    public ArtistController(ArtistRepository artistRepository,
                            ArtistFollowRepository followRepository,
                            PlaylistRepository playlistRepository,
                            SongRepository songRepository) {
        this.artistRepository = artistRepository;
        this.followRepository = followRepository;
        this.playlistRepository = playlistRepository;
        this.songRepository = songRepository;
    }

    // ---------------------- BASIC ARTIST ENDPOINTS ----------------------

    // GET /api/artists → list all artists
    @GetMapping
    public List<Artist> getAllArtists() {
        return artistRepository.findAll();
    }

    // GET /api/artists/search?query=x → search by name
    @GetMapping("/search")
    public List<Artist> search(@RequestParam String query) {
        return artistRepository.findByNameContainingIgnoreCase(query);
    }

    // GET /api/artists/{id} → single artist
    @GetMapping("/{id}")
    public ResponseEntity<Artist> getArtist(@PathVariable Long id) {
        return artistRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // GET /api/artists/{id}/songs → songs for that artist (by artist name)
    @GetMapping("/{id}/songs")
    public ResponseEntity<List<Song>> getArtistSongs(@PathVariable Long id) {
        Optional<Artist> opt = artistRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Artist artist = opt.get();
        List<Song> songs = songRepository.findByArtistIgnoreCase(artist.getName());
        return ResponseEntity.ok(songs);
    }

    // ---------------------- FOLLOW / UNFOLLOW ----------------------

    // GET /api/artists/followed?username=user123 → list followed artists for this user
    @GetMapping("/followed")
    public List<Artist> getFollowedArtists(@RequestParam String username) {
        List<ArtistFollow> follows = followRepository.findByUsername(username);
        return follows.stream()
                .map(ArtistFollow::getArtist)
                .collect(Collectors.toList());
    }

    // POST /api/artists/{id}/follow?username=user123
    // - creates ArtistFollow if not already followed
    // - creates (or reuses) a playlist with artist's name for this user
    // - adds some of that artist's songs into the playlist
    @PostMapping("/{id}/follow")
    public ResponseEntity<?> follow(@PathVariable Long id,
                                    @RequestParam String username) {
        Optional<Artist> opt = artistRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Artist artist = opt.get();

        // Check if already followed
        List<ArtistFollow> existing = followRepository.findByUsername(username);
        boolean already = existing.stream()
                .anyMatch(f -> f.getArtist().getId().equals(id));

        if (!already) {
            ArtistFollow follow = new ArtistFollow(username, artist);
            followRepository.save(follow);
        }

        // Create or find playlist named after the artist for this user
        String playlistName = artist.getName();
        List<Playlist> userPlaylists = playlistRepository.findByUsername(username);
        Playlist artistPlaylist = userPlaylists.stream()
                .filter(p -> p.getName().equalsIgnoreCase(playlistName))
                .findFirst()
                .orElseGet(() -> playlistRepository.save(new Playlist(playlistName, username)));

        // Add some top songs by this artist to that playlist
        List<Song> topSongs = songRepository.findTop10ByArtistIgnoreCase(artist.getName());
        artistPlaylist.getSongs().addAll(topSongs);
        playlistRepository.save(artistPlaylist);

        return ResponseEntity.ok().build();
    }

    // DELETE /api/artists/{id}/follow?username=user123
    // - deletes follow row(s)
    // - deletes the artist playlist for this user (so playlist disappears)
    @DeleteMapping("/{id}/follow")
    public ResponseEntity<?> unfollow(@PathVariable Long id,
                                      @RequestParam String username) {
        // 1. Get artist
        Artist artist = artistRepository.findById(id).orElse(null);
        if (artist == null) {
            return ResponseEntity.notFound().build();
        }

        // 2. Delete follow rows for this user+artist
        List<ArtistFollow> followsForUser = followRepository.findByUsername(username)
                .stream()
                .filter(f -> f.getArtist().getId().equals(id))
                .collect(Collectors.toList());

        if (followsForUser.isEmpty()) {
            // nothing to unfollow
            return ResponseEntity.noContent().build();
        }

        followRepository.deleteAll(followsForUser);

        // 3. Delete the playlist that has this artist's name for this user (if exists)
        List<Playlist> userPlaylists = playlistRepository.findByUsername(username);
        userPlaylists.stream()
                .filter(p -> p.getName().equalsIgnoreCase(artist.getName()))
                .findFirst()
                .ifPresent(playlistRepository::delete);

        return ResponseEntity.ok().build();
    }

    // ---------------------- ADMIN: UPLOAD ARTIST (IMAGE) ----------------------

    // POST /api/artists/upload
    // Form-data: name (text), image (file)
    @PostMapping("/upload")
    public ResponseEntity<?> uploadArtist(@RequestParam("name") String name,
                                          @RequestParam("image") MultipartFile imageFile) {
        if (name == null || name.isBlank() || imageFile.isEmpty()) {
            return ResponseEntity.badRequest().body("Name and image required");
        }
        try {
            // 1. Ensure upload directory exists: uploads/artists
            Path uploadDir = Paths.get("uploads/artists");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // 2. Build unique file name
            String originalName = imageFile.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_"
                    + (originalName != null ? originalName : "artist.jpg");

            Path target = uploadDir.resolve(fileName);

            // 3. Save file to disk
            Files.copy(imageFile.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // 4. URL that frontend will use (served by StaticResourceConfig)
            String imageUrl = "/artists/" + fileName;

            // 5. Save artist in DB
            Artist artist = new Artist(name, imageUrl);
            Artist saved = artistRepository.save(artist);

            return ResponseEntity.ok(saved);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to upload artist");
        }
    }
}
