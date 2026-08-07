package com.epicode.progettobackendsettimana2.services;

import com.epicode.progettobackendsettimana2.entities.Commento;
import com.epicode.progettobackendsettimana2.entities.Post;
import com.epicode.progettobackendsettimana2.entities.Utente;
import com.epicode.progettobackendsettimana2.exception.BadRequestException;
import com.epicode.progettobackendsettimana2.exception.NotFoundException;
import com.epicode.progettobackendsettimana2.repositories.CommentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service

public class CommentoService {

    private final CommentoRepository commentoRepository;
    private final UtenteService utenteService;
    private final PostService postService;

    public CommentoService(CommentoRepository commentoRepository,
                           UtenteService utenteService,
                           PostService postService) {
        this.commentoRepository = commentoRepository;
        this.utenteService = utenteService;
        this.postService = postService;
    }

    public Commento save(String testo, UUID utenteId, UUID postId) {
        if (testo == null || testo.isBlank()) {
            throw new BadRequestException("Il testo del commento non può essere vuota");
        }
        Utente autore = utenteService.findById(utenteId);
        Post post = postService.findById(postId);
        Commento nuovo = new Commento(testo, autore, post);
        return commentoRepository.save(nuovo);
    }

    public List<Commento> findAll() {
        return commentoRepository.findAll();
    }

    public Commento findById(UUID id) {
        return commentoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Commento " + id + " non trovato"));
    }

    public void findByIdAndDelete(UUID id) {
        Commento trovato = this.findById(id);
        commentoRepository.delete(trovato);
    }
}
