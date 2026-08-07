package com.epicode.progettobackendsettimana2.entities;

import jakarta.persistence.*;
import java.util.UUID;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "commenti")
@Getter
@Setter
@NoArgsConstructor
@ToString

public class Commento {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String testo;

    @Column(name = "data_pubblicazione", nullable = false)
    private LocalDateTime dataPubblicazione;

    @ManyToOne
    @JoinColumn(name = "utente_id", nullable = false)
    @ToString.Exclude
    private Utente utente;

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    @ToString.Exclude
    private Post post;

    public Commento(String testo, Utente utente, Post post) {
        this.testo = testo;
        this.utente = utente;
        this.post = post;
        this.dataPubblicazione = LocalDateTime.now();
    }
}