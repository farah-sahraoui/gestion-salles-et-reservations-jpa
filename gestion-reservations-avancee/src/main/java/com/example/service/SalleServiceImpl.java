package com.example.service;

import com.example.model.Salle;
import com.example.repository.SalleRepository;
import com.example.repository.SalleRepositoryImpl;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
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

    public SalleServiceImpl(EntityManagerFactory emf) {
        this.salleRepository = new SalleRepositoryImpl(emf);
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
        return salleRepository.findAvailableRooms(dateDebut, dateFin);
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteria) {
        List<Salle> salles = salleRepository.searchRooms(criteria);

        for (Salle salle : salles) {
            try {
                salle.getEquipements().size();
            } catch (Exception e) {
            }
        }

        return salles;
    }

    @Override
    public List<Salle> getPaginatedRooms(int page, int size) {
        return salleRepository.findWithPagination(page, size);
    }

    @Override
    public int getTotalPages(int pageSize) {
        long totalItems = salleRepository.count();
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    @Override
    public long countRooms() {
        return salleRepository.count();
    }
}