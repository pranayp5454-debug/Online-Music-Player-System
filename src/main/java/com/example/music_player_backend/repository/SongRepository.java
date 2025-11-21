package com.example.music_player_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.music_player_backend.model.Song;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findTop10ByArtistIgnoreCase(String artist);

    List<Song> findByArtistIgnoreCase(String artist);
}
