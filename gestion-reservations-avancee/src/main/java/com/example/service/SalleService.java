package com.example.service;

import com.example.model.Salle;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleService {

    void ajouterSalle(Salle salle);

    List<Salle> getAllRooms();

    List<Salle> findAvailableRooms(LocalDateTime dateDebut, LocalDateTime dateFin);

    List<Salle> searchRooms(Map<String, Object> criteria);

    List<Salle> getPaginatedRooms(int page, int size);

    int getTotalPages(int pageSize);

    long countRooms()
    ;
}