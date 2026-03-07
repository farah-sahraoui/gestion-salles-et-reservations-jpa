package com.example.repository;

import com.example.model.Salle;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SalleRepository {
    Salle findById(Long id);
    List<Salle> findAll();
    Salle save(Salle salle);
    void delete(Salle salle);
    long count();
    List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin);
    List<Salle> searchRooms(Map<String, Object> criteres);
    List<Salle> findWithPagination(int page, int pageSize);
    List<Salle> findPaginated(int page, int pageSize);  // 👈 Celle-ci manquait
    int getTotalPages(int pageSize);
}