package com.epicode.progettobackendsettimana2.repositories;

import com.epicode.progettobackendsettimana2.entities.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findByUtenteId(UUID utenteId);
}
