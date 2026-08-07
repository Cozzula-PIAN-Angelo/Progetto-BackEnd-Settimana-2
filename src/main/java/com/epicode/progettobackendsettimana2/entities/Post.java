package com.epicode.progettobackendsettimana2.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "post")
@Getter
@Setter
@NoArgsConstructor
@ToString

public class Post {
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

    public Post(String testo, Utente utente) {
        this.testo = testo;
        this.utente = utente;
        this.dataPubblicazione = LocalDateTime.now();
    }

}
