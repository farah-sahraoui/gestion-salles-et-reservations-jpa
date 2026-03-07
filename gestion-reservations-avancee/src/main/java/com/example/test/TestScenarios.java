package com.example.test;

import com.example.model.*;
import com.example.service.ReservationService;
import com.example.service.SalleService;
import com.example.util.PaginationResult;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TestScenarios {

    private final EntityManagerFactory emf;
    private final SalleService salleService;
    private final ReservationService reservationService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TestScenarios(EntityManagerFactory emf, SalleService salleService, ReservationService reservationService) {
        this.emf = emf;
        this.salleService = salleService;
        this.reservationService = reservationService;
    }

    public void runAllTests() {
        System.out.println("\n******************************************************");
        System.out.println("*   LANCEMENT DE LA SUITE DE TESTS FONCTIONNELS      *");
        System.out.println("******************************************************\n");

        testDisponibiliteCreneaux();
        testFiltrageAvance();
        testNavigationPages();
        testGestionConflits();
        testOptimisationRequetes();

        System.out.println("\n******************************************************");
        System.out.println("*   SUITE DE TESTS TERMINÉE AVEC SUCCÈS              *");
        System.out.println("******************************************************\n");
    }

    private void testDisponibiliteCreneaux() {
        System.out.println("\n------------------------------------------------------");
        System.out.println("SCENARIO 1 : VERIFICATION DES CRENEAUX LIBRES");
        System.out.println("------------------------------------------------------");

        LocalDateTime debutMatin = LocalDateTime.now().plusDays(2).withHour(8).withMinute(30);
        LocalDateTime finMatin = debutMatin.plusHours(4);

        System.out.println("> Recherche des espaces disponibles le " +
                debutMatin.format(FORMATTER) + " -> " + finMatin.format(FORMATTER));

        List<Salle> espacesLibres = salleService.findAvailableRooms(debutMatin, finMatin);

        System.out.println("  -> Resultat : " + espacesLibres.size() + " espace(s) disponible(s)");

        int limite = Math.min(3, espacesLibres.size());
        for (int idx = 0; idx < limite; idx++) {
            Salle salle = espacesLibres.get(idx);
            System.out.println("    - " + salle.getNom() + " (" + salle.getCapacite() + " pers.) - " + salle.getBatiment());
        }

        if (espacesLibres.size() > limite) {
            System.out.println("    - ... et " + (espacesLibres.size() - limite) + " autre(s)");
        }

        EntityManager em = emf.createEntityManager();
        try {
            List<Reservation> reservations = em.createQuery(
                            "SELECT r FROM Reservation r WHERE r.statut = :statut", Reservation.class)
                    .setParameter("statut", StatutReservation.CONFIRMEE)
                    .setMaxResults(1)
                    .getResultList();

            if (!reservations.isEmpty()) {
                Reservation reservationExistante = reservations.get(0);

                System.out.println("\n> Test d'exclusion sur creneau occupe :");
                System.out.println("  Creneau : " + reservationExistante.getDateDebut().format(FORMATTER) +
                        " -> " + reservationExistante.getDateFin().format(FORMATTER));
                System.out.println("  Salle concernée : " + reservationExistante.getSalle().getNom());

                List<Salle> libresSurCreneauOccupe = salleService.findAvailableRooms(
                        reservationExistante.getDateDebut(), reservationExistante.getDateFin());

                boolean salleExclue = !libresSurCreneauOccupe.contains(reservationExistante.getSalle());
                System.out.println("  -> Exclusion confirmee : " + (salleExclue ? "OUI" : "NON"));
            } else {
                System.out.println("\n  - Aucune réservation de reference trouvee pour ce test");
            }

        } finally {
            em.close();
        }
    }

    private void testFiltrageAvance() {
        System.out.println("\n------------------------------------------------------");
        System.out.println("SCENARIO 2 : RECHERCHE AVEC FILTRES MULTIPLES");
        System.out.println("------------------------------------------------------");

        // Filtre 1: Capacité et équipement spécifique
        Map<String, Object> filtres1 = new HashMap<>();
        filtres1.put("capaciteMin", 25);
        filtres1.put("equipement", 2L);

        System.out.println("> Filtre 1 : Capacite >= 25 + Visioconference");
        List<Salle> resultats1 = salleService.searchRooms(filtres1);

        System.out.println("  -> " + resultats1.size() + " salle(s) correspondante(s)");
        for (Salle s : resultats1) {
            System.out.print("    - " + s.getNom() + " (" + s.getCapacite() + " pers.)");
            // Gestion sécurisée des équipements
            try {
                System.out.println(" - " + s.getEquipements().size() + " equipement(s)");
            } catch (Exception e) {
                System.out.println(" - equipements non charges");
            }
        }

        Map<String, Object> filtres2 = new HashMap<>();
        filtres2.put("batiment", "Bâtiment B");
        filtres2.put("etage", 3);
        filtres2.put("capaciteMin", 15);

        System.out.println("\n> Filtre 2 : Batiment B, Etage 3, Capacite >= 15");
        List<Salle> resultats2 = salleService.searchRooms(filtres2);

        System.out.println("  -> " + resultats2.size() + " salle(s) trouvee(s)");
        for (Salle s : resultats2) {
            System.out.println("    - " + s.getNom() + " (Capacite: " + s.getCapacite() + ")");
        }

        Map<String, Object> filtres3 = new HashMap<>();
        filtres3.put("capaciteMin", 10);
        filtres3.put("capaciteMax", 40);
        filtres3.put("batiment", "Bâtiment A");
        filtres3.put("etage", 2);
        filtres3.put("equipement", 4L);

        System.out.println("\n> Filtre 3 : Recherche multicriteres avancee");
        List<Salle> resultats3 = salleService.searchRooms(filtres3);

        System.out.println("  -> " + resultats3.size() + " resultat(s)");
        for (Salle s : resultats3) {
            System.out.println("    - " + s.getNom());
            try {
                System.out.println("      Capacite: " + s.getCapacite() +
                        ", Equipements: " + s.getEquipements().size());
            } catch (Exception e) {
                System.out.println("      Capacite: " + s.getCapacite() + ", Equipements: (non charges)");
            }
        }
    }

    private void testNavigationPages() {
        System.out.println("\n------------------------------------------------------");
        System.out.println("SCENARIO 3 : NAVIGATION PAGINEE");
        System.out.println("------------------------------------------------------");

        int elementsParPage = 4;

        System.out.println("> Affichage pagine des salles (" + elementsParPage + " par page) :");

        long totalSalles = salleService.countRooms();
        int nombrePages = (int) ((totalSalles + elementsParPage - 1) / elementsParPage);

        System.out.println("  -> Total : " + totalSalles + " salles reparties sur " + nombrePages + " pages");

        for (int numeroPage = 1; numeroPage <= nombrePages; numeroPage++) {
            System.out.println("\n  Page " + numeroPage + "/" + nombrePages + " :");

            List<Salle> sallesPage = salleService.getPaginatedRooms(numeroPage, elementsParPage);

            for (Salle salle : sallesPage) {
                System.out.println("    - " + salle.getNom() + " (" + salle.getCapacite() + " places)");
            }
        }
        System.out.println("\n> Utilisation de l'objet PaginationResult :");

        List<Salle> premierePage = salleService.getPaginatedRooms(1, elementsParPage);
        PaginationResult<Salle> resultatPagine = new PaginationResult<>(
                premierePage, 1, elementsParPage, totalSalles
        );

        System.out.println("  -> Parametres actuels :");
        System.out.println("    - Page : " + resultatPagine.getCurrentPage());
        System.out.println("    - Taille : " + resultatPagine.getPageSize());
        System.out.println("    - Total pages : " + resultatPagine.getTotalPages());
        System.out.println("    - Total elements : " + resultatPagine.getTotalItems());
        System.out.println("    - Page suivante disponible : " + (resultatPagine.hasNext() ? "Oui" : "Non"));
        System.out.println("    - Page precedente disponible : " + (resultatPagine.hasPrevious() ? "Oui" : "Non"));
    }

    private void testGestionConflits() {
        System.out.println("\n------------------------------------------------------");
        System.out.println("SCENARIO 4 : GESTION DES CONFLITS D'ACCES");
        System.out.println("------------------------------------------------------");

        EntityManager em = emf.createEntityManager();
        Reservation reservationTest = null;

        try {
            List<Reservation> reservations = em.createQuery(
                            "SELECT r FROM Reservation r WHERE r.statut = :statut ORDER BY r.id", Reservation.class)
                    .setParameter("statut", StatutReservation.CONFIRMEE)
                    .setMaxResults(1)
                    .getResultList();

            if (!reservations.isEmpty()) {
                reservationTest = reservations.get(0);

                System.out.println("> Reservation selectionnee pour le test :");
                System.out.println("  ID: " + reservationTest.getId());
                System.out.println("  Salle: " + reservationTest.getSalle().getNom());
                System.out.println("  Date: " + reservationTest.getDateDebut().format(FORMATTER));
                System.out.println("  Version actuelle: " + reservationTest.getVersion());
            } else {
                System.out.println("- Aucune reservation trouvee pour le test");
                return;
            }

        } finally {
            em.close();
        }

        final Long idReservation = reservationTest.getId();
        final String motifOriginal = reservationTest.getMotif();
        final LocalDateTime finOriginale = reservationTest.getDateFin();

        CountDownLatch starter = new CountDownLatch(1);
        ExecutorService threadPool = Executors.newFixedThreadPool(2);

        threadPool.submit(() -> {
            try {
                starter.await();
                System.out.println("\n  [Thread-1] Debut de la transaction...");

                EntityManager em1 = emf.createEntityManager();
                try {
                    em1.getTransaction().begin();

                    Reservation r1 = em1.find(Reservation.class, idReservation);
                    System.out.println("  [Thread-1] Version lue : " + r1.getVersion());

                    Thread.sleep(1200);

                    String nouveauMotif = motifOriginal + " (modifie par Thread-1)";
                    r1.setMotif(nouveauMotif);

                    em1.merge(r1);
                    em1.getTransaction().commit();
                    System.out.println("  [Thread-1] Mise à jour reussie");

                } catch (OptimisticLockException ole) {
                    System.out.println("  [Thread-1] Conflit detecte (OptimisticLockException)");
                    if (em1.getTransaction().isActive()) {
                        em1.getTransaction().rollback();
                    }
                } catch (Exception ex) {
                    System.out.println("  [Thread-1] Erreur : " + ex.getMessage());
                } finally {
                    em1.close();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        threadPool.submit(() -> {
            try {
                starter.await();
                // Petit délai pour que Thread-1 commence en premier
                Thread.sleep(200);
                System.out.println("  [Thread-2] Debut de la transaction...");

                EntityManager em2 = emf.createEntityManager();
                try {
                    em2.getTransaction().begin();

                    Reservation r2 = em2.find(Reservation.class, idReservation);
                    System.out.println("  [Thread-2] Version lue : " + r2.getVersion());

                    LocalDateTime nouvelleFin = finOriginale.plusHours(2);
                    r2.setDateFin(nouvelleFin);

                    em2.merge(r2);
                    em2.getTransaction().commit();
                    System.out.println("  [Thread-2] Mise à jour reussie");

                } catch (OptimisticLockException ole) {
                    System.out.println("  [Thread-2] Conflit detecte (OptimisticLockException)");
                    if (em2.getTransaction().isActive()) {
                        em2.getTransaction().rollback();
                    }
                } catch (Exception ex) {
                    System.out.println("  [Thread-2] Erreur : " + ex.getMessage());
                } finally {
                    em2.close();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        starter.countDown();

        threadPool.shutdown();
        try {
            threadPool.awaitTermination(8, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            System.err.println("Interruption lors de l'attente des threads");
        }

        em = emf.createEntityManager();
        try {
            Reservation etatFinal = em.find(Reservation.class, idReservation);
            System.out.println("\n> Etat final apres les modifications concurrentes :");
            System.out.println("  ID: " + etatFinal.getId());
            System.out.println("  Motif: " + etatFinal.getMotif());
            System.out.println("  Date fin: " + etatFinal.getDateFin().format(FORMATTER));
            System.out.println("  Version: " + etatFinal.getVersion());

            boolean conflitResolu = etatFinal.getVersion() > reservationTest.getVersion();
            System.out.println("  -> Conflit gere : " + (conflitResolu ? "Oui" : "Non"));

        } finally {
            em.close();
        }
    }

    private void testOptimisationRequetes() {
        System.out.println("\n------------------------------------------------------");
        System.out.println("SCENARIO 5 : EVALUATION DES PERFORMANCES");
        System.out.println("------------------------------------------------------");

        // Test 1 : Accès sans cache
        System.out.println("> Test d'acces aux entites (sans cache) :");

        emf.getCache().evictAll();
        System.out.println("  Cache vide");

        long debut = System.nanoTime();

        for (int iteration = 0; iteration < 75; iteration++) {
            EntityManager em = emf.createEntityManager();
            try {
                Long idSalle = (long) (iteration % 15 + 1);
                Salle salle = em.find(Salle.class, idSalle);
                // Chargement des équipements
                if (salle != null) {
                    salle.getEquipements().size();
                }
            } finally {
                em.close();
            }
        }

        long duree1 = (System.nanoTime() - debut) / 1_000_000; // Conversion en ms
        System.out.println("  -> Temps d'execution : " + duree1 + " ms");

        // Test 2 : Accès avec cache
        System.out.println("\n> Test d'acces aux entites (avec cache) :");

        debut = System.nanoTime();

        for (int iteration = 0; iteration < 75; iteration++) {
            EntityManager em = emf.createEntityManager();
            try {
                Long idSalle = (long) (iteration % 15 + 1);
                Salle salle = em.find(Salle.class, idSalle);
                if (salle != null) {
                    salle.getEquipements().size();
                }
            } finally {
                em.close();
            }
        }

        long duree2 = (System.nanoTime() - debut) / 1_000_000;
        long gain = duree1 - duree2;
        double pourcentageGain = duree1 > 0 ? (gain * 100.0) / duree1 : 0;

        System.out.println("  -> Temps d'execution : " + duree2 + " ms");
        System.out.println("  -> Gain de performance : " + gain + " ms (" +
                String.format("%.1f", pourcentageGain) + "%)");

        System.out.println("\n> Test de mise en cache des requetes :");

        debut = System.nanoTime();

        for (int iteration = 0; iteration < 15; iteration++) {
            EntityManager em = emf.createEntityManager();
            try {
                List<Salle> salles = em.createQuery(
                                "SELECT s FROM Salle s WHERE s.capacite >= :minCapacite ORDER BY s.nom", Salle.class)
                        .setParameter("minCapacite", 25)
                        .getResultList();
                salles.size(); // Consommation du résultat
            } finally {
                em.close();
            }
        }

        long dureeRequetesSansCache = (System.nanoTime() - debut) / 1_000_000;
        System.out.println("  -> Sans cache de requete : " + dureeRequetesSansCache + " ms");

        debut = System.nanoTime();

        for (int iteration = 0; iteration < 15; iteration++) {
            EntityManager em = emf.createEntityManager();
            try {
                List<Salle> salles = em.createQuery(
                                "SELECT s FROM Salle s WHERE s.capacite >= :minCapacite ORDER BY s.nom", Salle.class)
                        .setParameter("minCapacite", 25)
                        .setHint("org.hibernate.cacheable", "true")
                        .getResultList();
                salles.size();
            } finally {
                em.close();
            }
        }

        long dureeRequetesAvecCache = (System.nanoTime() - debut) / 1_000_000;
        long gainRequetes = dureeRequetesSansCache - dureeRequetesAvecCache;

        System.out.println("  -> Avec cache de requete : " + dureeRequetesAvecCache + " ms");
        System.out.println("  -> Gain : " + gainRequetes + " ms");

        System.out.println("\n> Synthese des performances :");
        System.out.println("  - Acces entites sans cache : " + duree1 + " ms");
        System.out.println("  - Acces entites avec cache : " + duree2 + " ms");
        System.out.println("  - Requetes sans cache : " + dureeRequetesSansCache + " ms");
        System.out.println("  - Requetes avec cache : " + dureeRequetesAvecCache + " ms");
    }
}