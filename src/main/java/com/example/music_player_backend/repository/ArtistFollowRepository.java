package com.example.music_player_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.music_player_backend.model.ArtistFollow;

public interface ArtistFollowRepository extends JpaRepository<ArtistFollow, Long> {
    List<ArtistFollow> findByUsername(String username);
}
