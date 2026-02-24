package com.example.service;

import com.example.model.Salle;
import com.example.repository.SalleRepository;

import javax.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleServiceImpl implements SalleService {

    private EntityManager em;
    private SalleRepository salleRepository;

    public SalleServiceImpl(EntityManager em, SalleRepository salleRepository) {
        this.em = em;
        this.salleRepository = salleRepository;
    }

    @Override
    public void ajouterSalle(Salle salle) {

        salleRepository.save(salle);
    }

    @Override
    public List<Salle> getAllRooms() {

        return salleRepository.findAll();
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime dateDebut, LocalDateTime dateFin) {

        return salleRepository.rechercherSallesDisponibles(dateDebut, dateFin);
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {

        return salleRepository.search(criteria);
    }

    @Override
    public List<Salle> getPaginatedRooms(int page, int size) {

        return salleRepository.findPaginated(page, size);
    }

    @Override
    public int getTotalPages(int pageSize) {

        long totalItems = salleRepository.count();

        return (int) Math.ceil((double) totalItems / pageSize);
    }
}