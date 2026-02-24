package com.example.repository;

import com.example.model.Salle;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleRepository {

    void save(Salle salle);

    List<Salle> findAll();

    Salle findById(Long id);

    void delete(Salle salle);

    List<Salle> rechercherSallesDisponibles(LocalDateTime dateDebut, LocalDateTime dateFin);

    List<Salle> search(Map<String, Object> criteria);

    long count();

    List<Salle> findPaginated(int page, int size);
}