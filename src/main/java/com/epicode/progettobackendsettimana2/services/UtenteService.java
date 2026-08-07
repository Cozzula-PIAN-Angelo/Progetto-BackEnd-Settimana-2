package com.epicode.progettobackendsettimana2.services;

import com.epicode.progettobackendsettimana2.exception.BadRequestException;
import com.epicode.progettobackendsettimana2.entities.Utente;
import com.epicode.progettobackendsettimana2.exception.NotFoundException;
import com.epicode.progettobackendsettimana2.repositories.UtenteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UtenteService {


    private final UtenteRepository utenteRepository;

    public UtenteService(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    public Utente save(Utente u) {
        if (utenteRepository.existsByUsername(u.getUsername())) {
            throw new BadRequestException("Username " + u.getUsername() + " già esistente");
        }
        if (utenteRepository.existsByEmail(u.getEmail())) {
            throw new BadRequestException("Email " + u.getEmail() + " già esistente");
        }
        return (utenteRepository.save(u));
    }

    public List<Utente> findAll() {
        return utenteRepository.findAll();
    }

    public Utente findById(UUID id) {
        return utenteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Utente " + id + " non trovato"));
    }

    public void findByIdAndDelete(UUID id) {
        Utente trovato = this.findById(id);
        utenteRepository.delete(trovato);
    }
}