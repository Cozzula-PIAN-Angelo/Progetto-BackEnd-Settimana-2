package com.epicode.progettobackendsettimana2;

import com.epicode.progettobackendsettimana2.entities.*;
import com.epicode.progettobackendsettimana2.services.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataRunner implements CommandLineRunner {

    private final UtenteService utenteService;
    private final PostService postService;
    private final CommentoService commentoService;
    private final LikeService likeService;

    public DataRunner(UtenteService utenteService, PostService postService,
                      CommentoService commentoService, LikeService likeService) {
        this.utenteService = utenteService;
        this.postService = postService;
        this.commentoService = commentoService;
        this.likeService = likeService;
    }

    @Override
    public void run(String... args) {
        // 1. crea utenti
        Utente angelo = utenteService.save(new Utente("angelo", "Angelo", "Cozzula", "angelo@mail.com"));
        Utente marco = utenteService.save(new Utente("marco", "Marco", "Rossi", "marco@mail.com"));

        // 2. crea post
        Post p1 = postService.save("Primo post!", angelo.getId());
        Post p2 = postService.save("Ciao a tutti", marco.getId());

        // 3. commenti
        commentoService.save("Bel post", marco.getId(), p1.getId());

        // 4. like
        likeService.save(marco.getId(), p1.getId());

        // 5. TEST DEL VINCOLO — deve fallire
        try {
            likeService.save(marco.getId(), p1.getId());
            System.out.println("ERRORE: like duplicato accettato!");
        } catch (Exception e) {
            System.out.println("Vincolo OK: " + e.getMessage());
        }

        // 6. lettura con Stream
        System.out.println("\n--- UTENTI ---");
        utenteService.findAll().stream()
                .map(Utente::getUsername)
                .forEach(System.out::println);

        System.out.println("\nLike sul post 1: " + likeService.countByPost(p1.getId()));
    }
}