package com.example;

import com.example.model.Salle;
import com.example.repository.SalleRepository;
import com.example.repository.SalleRepositoryImpl;
import com.example.service.SalleService;
import com.example.service.SalleServiceImpl;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.util.List;

public class App {

    public static void main(String[] args) {

        System.out.println("=== Démarrage application ===");

        EntityManagerFactory emf =
                Persistence.createEntityManagerFactory("gestion-reservations");

        EntityManager em = emf.createEntityManager();

        SalleRepository salleRepository =
                new SalleRepositoryImpl(em);

        SalleService salleService =
                new SalleServiceImpl(em, salleRepository);

        Salle salle1 = new Salle("Salle Conférence", 50);
        salle1.setDescription("Grande salle");
        salle1.setBatiment("Bloc A");
        salle1.setEtage(1);

        salleService.ajouterSalle(salle1);

        System.out.println("Salle sauvegardée !");

        List<Salle> salles = salleService.getAllRooms();

        for (Salle s : salles) {

            System.out.println("Nom: " + s.getNom());
            System.out.println("Capacité: " + s.getCapacite());
            System.out.println("Batiment: " + s.getBatiment());
        }

        List<Salle> disponibles =
                salleService.findAvailableRooms(
                        LocalDateTime.now(),
                        LocalDateTime.now().plusHours(2)
                );

        System.out.println("Salles disponibles: " + disponibles.size());

        em.close();
        emf.close();

        System.out.println("=== Fin application ===");
    }
}