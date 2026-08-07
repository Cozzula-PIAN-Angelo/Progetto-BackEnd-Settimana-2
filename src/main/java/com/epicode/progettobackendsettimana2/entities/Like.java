package com.epicode.progettobackendsettimana2.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.util.UUID;

@Entity
@Table(name = "likes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"utente_id", "post_id"})
})
@Getter
@Setter
@NoArgsConstructor
@ToString

public class Like {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "utente_id", nullable = false)
    @ToString.Exclude
    private Utente utente;

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    @ToString.Exclude
    private Post post;

    public Like(Utente utente, Post post) {
        this.utente = utente;
        this.post = post;
    }


}
