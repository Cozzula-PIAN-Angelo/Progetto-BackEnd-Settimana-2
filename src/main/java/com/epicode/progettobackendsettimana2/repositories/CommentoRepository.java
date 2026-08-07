package com.epicode.progettobackendsettimana2.repositories;

import com.epicode.progettobackendsettimana2.entities.Commento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CommentoRepository extends JpaRepository<Commento, UUID> {
    List<Commento> findByPostId(UUID postId);
    List<Commento> findByUtenteId(UUID utenteId);
}
