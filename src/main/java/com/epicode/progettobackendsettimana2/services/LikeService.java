package com.epicode.progettobackendsettimana2.services;

import com.epicode.progettobackendsettimana2.entities.Like;
import com.epicode.progettobackendsettimana2.entities.Post;
import com.epicode.progettobackendsettimana2.entities.Utente;
import com.epicode.progettobackendsettimana2.exception.BadRequestException;
import com.epicode.progettobackendsettimana2.exception.NotFoundException;
import com.epicode.progettobackendsettimana2.repositories.LikeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service

public class LikeService {

    private final LikeRepository likeRepository;
    private final UtenteService utenteService;
    private final PostService postService;

    public LikeService(LikeRepository likeRepository,
                       UtenteService utenteService,
                       PostService postService) {
        this.likeRepository = likeRepository;
        this.utenteService = utenteService;
        this.postService = postService;
    }

    public Like save(UUID utenteId, UUID postId) {
        if (likeRepository.existsByUtenteIdAndPostId(utenteId, postId)) {
            throw new BadRequestException("L'utente ha già messo like a questo post");
        }
        Utente utente = utenteService.findById(utenteId);
        Post post = postService.findById(postId);
        Like nuovo = new Like(utente, post);
        return likeRepository.save(nuovo);
    }
    public void removeLike(UUID utenteId, UUID postId) {
        Like trovato = likeRepository.findByUtenteIdAndPostId(utenteId, postId)
                .orElseThrow(() -> new NotFoundException("Like non trovato"));
        likeRepository.delete(trovato);
    }

    public List<Like> findAll() {
        return likeRepository.findAll();
    }

    public long countByPost(UUID postId) {
        return likeRepository.countByPostId(postId);
    }
}

