package com.epicode.progettobackendsettimana2.repositories;

import com.epicode.progettobackendsettimana2.entities.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LikeRepository extends JpaRepository<Like, UUID> {
    boolean existsByUtenteIdAndPostId(UUID utenteId, UUID postId);
    Optional<Like> findByUtenteIdAndPostId(UUID utenteId, UUID postId);
    long countByPostId(UUID postId);
}