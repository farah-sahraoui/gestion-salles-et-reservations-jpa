package com.example;

import com.example.model.*;
import com.example.repository.*;
import com.example.service.*;
import com.example.test.TestScenarios;
import com.example.util.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App {

    private static final String VERSION = "2.0.0";
    private static final DateTimeFormatter FORMAT_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final Logger LOGGER = Logger.getLogger(App.class.getName());

    public static void main(String[] args) {
        afficherBanniere();

        EntityManagerFactory emf = null;

        try {
            System.out.print(" Connexion à la base de données... ");
            emf = Persistence.createEntityManagerFactory("gestion-reservations");
            System.out.println(" Connecté");

            System.out.print(" Initialisation des repositories... ");
            SalleRepository salleRepository = new SalleRepositoryImpl(emf);
            ReservationRepository reservationRepository = new ReservationRepository(emf);
            UtilisateurRepository utilisateurRepository = new UtilisateurRepository(emf);
            System.out.println(" OK");

            System.out.print(" Initialisation des services... ");
            SalleService salleService = new SalleServiceImpl(emf);

            ReservationService reservationService = new ReservationService(
                    reservationRepository,
                    salleRepository,
                    utilisateurRepository
            );
            System.out.println(" OK");


            Scanner scanner = new Scanner(System.in);
            boolean quitter = false;

            while (!quitter) {
                afficherMenu();

                int choix = lireChoix(scanner);

                switch (choix) {
                    case 1:
                        initialiserDonneesTest(emf, scanner);
                        break;
                    case 2:
                        executerTests(emf, salleService, reservationService);
                        break;
                    case 3:
                        executerMigration(scanner);
                        break;
                    case 4:
                        genererRapportPerformance(emf);
                        break;
                    case 5:
                        verifierStatistiques(emf);
                        break;
                    case 6:
                        quitter = true;
                        System.out.println("\n Au revoir ! À bientôt.");
                        break;
                    default:
                        System.out.println(" Choix invalide. Veuillez saisir un nombre entre 1 et 6.");
                }
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erreur critique : " + e.getMessage(), e);
            System.err.println("\n Erreur critique : " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (emf != null && emf.isOpen()) {
                emf.close();
                System.out.println(" Déconnexion de la base de données effectuée.");
            }
        }
    }

    private static String ligne(char c, int longueur) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < longueur; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private static void afficherBanniere() {
        System.out.println("\n" + ligne('=', 60));
        System.out.println("   GESTION DE RÉSERVATIONS DE SALLES   Version " + VERSION);
        System.out.println(ligne('=', 60));
        System.out.println("Démarré le : " + LocalDateTime.now().format(FORMAT_HEURE));
        System.out.println(ligne('-', 60));
    }

    private static void afficherMenu() {
        System.out.println("\n" + ligne('-', 50));
        System.out.println("MENU PRINCIPAL");
        System.out.println(ligne('-', 50));
        System.out.println("1.  Initialiser les données de test");
        System.out.println("2.  Exécuter les scénarios de test");
        System.out.println("3.  Exécuter la migration de base de données");
        System.out.println("4.  Générer un rapport de performance");
        System.out.println("5.  Voir les statistiques");
        System.out.println("6.  Quitter");
        System.out.println(ligne('-', 50));
        System.out.print(" Votre choix : ");
    }

    private static int lireChoix(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    private static void initialiserDonneesTest(EntityManagerFactory emf, Scanner scanner) {
        System.out.println("\n" + ligne('-', 50));
        System.out.println(" INITIALISATION DES DONNÉES DE TEST");
        System.out.println(ligne('-', 50));

        System.out.print("  Cette opération va créer des données factices. Confirmer (o/n) : ");
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (confirmation.equals("o") || confirmation.equals("oui")) {
            System.out.println("\n Lancement de l'initialisation...");
            DataInitializer initializer = new DataInitializer(emf);
            initializer.initializeData();
        } else {
            System.out.println(" Opération annulée.");
        }
    }


    private static void executerTests(EntityManagerFactory emf,
                                      SalleService salleService,
                                      ReservationService reservationService) {
        System.out.println("\n" + ligne('-', 50));
        System.out.println(" EXÉCUTION DES TESTS FONCTIONNELS");
        System.out.println(ligne('-', 50));

        System.out.println("Début des tests à " + LocalDateTime.now().format(FORMAT_HEURE));
        System.out.println();

        TestScenarios tests = new TestScenarios(emf, salleService, reservationService);
        tests.runAllTests();

        System.out.println("\n Tests terminés à " + LocalDateTime.now().format(FORMAT_HEURE));
    }

    private static void executerMigration(Scanner scanner) {
        System.out.println("\n" + ligne('-', 50));
        System.out.println(" MIGRATION DE BASE DE DONNÉES");
        System.out.println(ligne('-', 50));

        System.out.println("Cette opération va modifier la structure de la base de données.");
        System.out.println("Configuration par défaut :");
        System.out.println("  • URL: jdbc:h2:mem:testdb (H2 par défaut)");
        System.out.println("  • Utilisateur: root");
        System.out.println("  • Mot de passe: (vide)");

        System.out.print("\nVoulez-vous continuer ? (o/n) : ");
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (confirmation.equals("o") || confirmation.equals("oui")) {
            System.out.print("Souhaitez-vous modifier les paramètres ? (o/n) : ");
            String modifier = scanner.nextLine().trim().toLowerCase();

            String url = "jdbc:mysql://localhost:3306/reservation_salles?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String password = "";

            if (modifier.equals("o") || modifier.equals("oui")) {
                System.out.print("URL JDBC [" + url + "] : ");
                String nouvelleUrl = scanner.nextLine().trim();
                if (!nouvelleUrl.isEmpty()) {
                    url = nouvelleUrl;
                }

                System.out.print("Utilisateur [" + user + "] : ");
                String nouvelUser = scanner.nextLine().trim();
                if (!nouvelUser.isEmpty()) {
                    user = nouvelUser;
                }

                System.out.print("Mot de passe : ");
                password = scanner.nextLine().trim();
            }

            System.out.println("\n Lancement de la migration...");
            DatabaseMigrationTool migrationTool = new DatabaseMigrationTool(
                    "jdbc:h2:mem:testdb",
                    "sa",
                    ""
            );
            migrationTool.setContinueOnError(false);
            migrationTool.setShowQueries(true);

            boolean succes = migrationTool.executeMigration();

            if (succes) {
                System.out.println("\n Migration effectuée avec succès !");
            } else {
                System.out.println("\n La migration a rencontré des erreurs.");
            }
        } else {
            System.out.println(" Migration annulée.");
        }
    }

    private static void genererRapportPerformance(EntityManagerFactory emf) {
        System.out.println("\n" + ligne('-', 50));
        System.out.println(" GÉNÉRATION DU RAPPORT DE PERFORMANCE");
        System.out.println(ligne('-', 50));

        System.out.println("Analyse des performances en cours...");
        System.out.println("Cela peut prendre quelques instants.\n");

        PerformanceReport report = new PerformanceReport(emf);
        report.executerTestsPerformance();
    }


    private static void verifierStatistiques(EntityManagerFactory emf) {
        System.out.println("\n" + ligne('-', 50));
        System.out.println(" STATISTIQUES DE LA BASE DE DONNÉES");
        System.out.println(ligne('-', 50));

        EntityManager em = emf.createEntityManager();
        try {
            Long nbUtilisateurs = em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class).getSingleResult();
            Long nbSalles = em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class).getSingleResult();
            Long nbEquipements = em.createQuery("SELECT COUNT(e) FROM Equipement e", Long.class).getSingleResult();
            Long nbReservations = em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class).getSingleResult();

            System.out.println("\n Récapitulatif des données :");
            System.out.println("  • Utilisateurs : " + nbUtilisateurs);
            System.out.println("  • Salles : " + nbSalles);
            System.out.println("  • Équipements : " + nbEquipements);
            System.out.println("  • Réservations : " + nbReservations);

            try {
                Long nbReservationsActives = em.createQuery(
                                "SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut", Long.class)
                        .setParameter("statut", StatutReservation.CONFIRMEE)
                        .getSingleResult();

                Long nbReservationsAnnulees = em.createQuery(
                                "SELECT COUNT(r) FROM Reservation r WHERE r.statut = :statut", Long.class)
                        .setParameter("statut", StatutReservation.ANNULEE)
                        .getSingleResult();

                System.out.println("      - Actives : " + nbReservationsActives);
                System.out.println("      - Annulées : " + nbReservationsAnnulees);
            } catch (Exception e) {

            }

        } finally {
            em.close();
        }
    }
}
