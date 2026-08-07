package com.epicode.progettobackendsettimana2.services;


import com.epicode.progettobackendsettimana2.entities.Post;
import com.epicode.progettobackendsettimana2.entities.Utente;
import com.epicode.progettobackendsettimana2.exception.BadRequestException;
import com.epicode.progettobackendsettimana2.exception.NotFoundException;
import com.epicode.progettobackendsettimana2.repositories.PostRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final UtenteService utenteService;

    public PostService(PostRepository postRepository, UtenteService utenteService) {
        this.postRepository = postRepository;
        this.utenteService = utenteService;
    }

    public Post save(String testo, UUID utenteId) {

        if (testo == null || testo.isBlank()) {
            throw new BadRequestException("Il testo del post non può essere vuoto");
        }
        Utente autore = utenteService.findById(utenteId);
        Post nuovo = new Post(testo, autore);
        return postRepository.save(nuovo);
    }
    public List<Post> findAll() {
        return postRepository.findAll();
    }

        public Post findById(UUID id) {
            return postRepository.findById(id)
                    .orElseThrow(() -> new NotFoundException("Post " + id + " non trovato"));
        }

        public void findByIdAndDelete (UUID id){
            Post trovato = this.findById(id);
            postRepository.delete(trovato);
        }
    }
