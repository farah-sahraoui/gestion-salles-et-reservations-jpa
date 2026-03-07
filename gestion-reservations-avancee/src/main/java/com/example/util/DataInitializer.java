package com.example.util;

import com.example.model.*;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;

public class DataInitializer {

    private final EntityManagerFactory entityManagerFactory;
    private final Random random = new Random();

    private final String[] nomsEquipements = {
            "Projecteur HD", "Écran interactif", "Système de visioconférence",
            "Tableau blanc", "Système audio", "Microphones sans fil",
            "Ordinateur fixe", "Connexion WiFi", "Climatisation",
            "Prises électriques"
    };

    private final String[] descriptionsEquipements = {
            "Projecteur haute définition 4K",
            "Écran tactile 65 pouces",
            "Système complet avec caméra HD",
            "Tableau blanc magnétique 2m x 1m",
            "Système audio avec 4 haut-parleurs",
            "Set de 4 microphones sans fil",
            "PC avec Windows 11 et suite Office",
            "WiFi 6 avec débit jusqu'à 1 Gbps",
            "Climatisation réglable",
            "10 prises électriques réparties"
    };

    private final String[] noms = {
            "Martin", "Bernard", "Dubois", "Thomas", "Robert",
            "Richard", "Petit", "Durand", "Leroy", "Moreau",
            "Simon", "Laurent", "Lefebvre", "Michel", "Garcia"
    };

    private final String[] prenoms = {
            "Jean", "Marie", "Pierre", "Sophie", "Thomas",
            "Catherine", "Nicolas", "Isabelle", "Philippe", "Nathalie",
            "Michel", "Françoise", "Patrick", "Monique", "René"
    };

    private final String[] departements = {
            "Ressources Humaines", "Informatique", "Finance",
            "Marketing", "Commercial", "Production",
            "Recherche et Développement", "Juridique", "Communication"
    };

    private final String[] motifs = {
            "Réunion d'équipe", "Entretien", "Formation",
            "Présentation client", "Brainstorming", "Réunion de projet",
            "Conférence", "Atelier", "Séminaire"
    };

    public DataInitializer(EntityManagerFactory emf) {
        this.entityManagerFactory = emf;
    }

    public void initializeData() {
        EntityManager em = entityManagerFactory.createEntityManager();
        try {
            System.out.println("\n======================================================");
            System.out.println("  INITIALISATION DES DONNÉES DE TEST");
            System.out.println("======================================================\n");

            em.getTransaction().begin();

            System.out.print("Création des équipements... ");
            Equipement[] equipements = createEquipements(em);
            System.out.println(equipements.length + " équipements créés");

            System.out.print("Création des utilisateurs... ");
            Utilisateur[] utilisateurs = createUtilisateurs(em);
            System.out.println(utilisateurs.length + " utilisateurs créés");

            System.out.print("Création des salles... ");
            Salle[] salles = createSalles(em, equipements);
            System.out.println(salles.length + " salles créées");

            System.out.print("Création des réservations... ");
            int nbReservations = createReservations(em, utilisateurs, salles);
            System.out.println(nbReservations + " réservations créées");

            em.getTransaction().commit();

            System.out.println("\n======================================================");
            System.out.println("  INITIALISATION TERMINÉE AVEC SUCCÈS !");
            System.out.println("======================================================");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("\nErreur lors de l'initialisation : " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private Equipement[] createEquipements(EntityManager em) {
        System.out.println("Création des équipements...");

        Equipement[] equipements = new Equipement[10];

        String[] nomsEquipements = {
                "Projecteur HD", "Écran interactif", "Système de visioconférence",
                "Tableau blanc", "Système audio", "Microphones sans fil",
                "Ordinateur fixe", "Connexion WiFi", "Système de climatisation",
                "Prises électriques multiples"
        };

        String[] descriptions = {
                "Projecteur haute définition 4K",
                "Écran tactile 65 pouces",
                "Système complet avec caméra HD",
                "Tableau blanc magnétique 2m x 1m",
                "Système audio avec 4 haut-parleurs",
                "Set de 4 microphones sans fil",
                "PC avec Windows 11 et suite Office",
                "WiFi 6 avec débit jusqu'à 1 Gbps",
                "Climatisation réglable",
                "10 prises électriques réparties"
        };

        String[] references = {
                "PROJ-4K-001", "ECRAN-T-65", "VISIO-HD-100",
                "TB-MAG-2X1", "AUDIO-4HP", "MIC-SF-4",
                "PC-W11-OFF", "WIFI-6-1G", "CLIM-REG",
                "PRISES-10"
        };

        for (int i = 0; i < equipements.length; i++) {

            equipements[i] = new Equipement(nomsEquipements[i], descriptions[i]);
            equipements[i].setReference(references[i]);

            if (equipements[i].getNom() == null) {
                System.err.println(" Attention: nom null pour l'équipement " + i);
            }

            em.persist(equipements[i]);
        }

        return equipements;
    }

    private Utilisateur[] createUtilisateurs(EntityManager em) {
        Utilisateur[] utilisateurs = new Utilisateur[15];

        for (int i = 0; i < utilisateurs.length; i++) {
            String nom = noms[i % noms.length];
            String prenom = prenoms[i % prenoms.length];
            String email = prenom.toLowerCase() + "." + nom.toLowerCase() + "@example.com";

            utilisateurs[i] = new Utilisateur(nom, prenom, email);
            utilisateurs[i].setTelephone("06" + (10000000 + random.nextInt(90000000)));
            utilisateurs[i].setDepartement(departements[i % departements.length]);

            em.persist(utilisateurs[i]);
        }

        return utilisateurs;
    }

    private Salle[] createSalles(EntityManager em, Equipement[] equipements) {
        System.out.println("Création des salles...");

        Salle[] salles = new Salle[12];

        for (int i = 0; i < 4; i++) {

            salles[i] = new Salle("Salle A" + (i+1), 10 + i*2);
            salles[i].setDescription("Salle de réunion standard");
            salles[i].setBatiment("Bâtiment A");
            salles[i].setEtage(i + 1);

            if (salles[i].getCapacite() == 0) {
                System.err.println(" Attention: capacité 0 pour " + salles[i].getNom());
            }

            salles[i].addEquipement(equipements[3]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[9]);

            if (i % 2 == 0) {
                salles[i].addEquipement(equipements[0]);
            }

            em.persist(salles[i]);
        }

        for (int i = 4; i < 8; i++) {
            salles[i] = new Salle("Salle B" + (i-3), 20 + (i-4)*5);  // ← capacité définie
            salles[i].setDescription("Salle de formation");
            salles[i].setBatiment("Bâtiment B");
            salles[i].setEtage(i - 3);

            salles[i].addEquipement(equipements[0]);
            salles[i].addEquipement(equipements[3]);
            salles[i].addEquipement(equipements[6]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[9]);

            em.persist(salles[i]);
        }

        for (int i = 8; i < 12; i++) {
            salles[i] = new Salle("Salle C" + (i-7), 50 + (i-8)*10);  // ← capacité définie
            salles[i].setDescription("Salle de conférence");
            salles[i].setBatiment("Bâtiment C");
            salles[i].setEtage(i - 7);

            salles[i].addEquipement(equipements[0]);
            salles[i].addEquipement(equipements[2]);
            salles[i].addEquipement(equipements[4]);
            salles[i].addEquipement(equipements[5]);
            salles[i].addEquipement(equipements[7]);
            salles[i].addEquipement(equipements[8]);
            salles[i].addEquipement(equipements[9]);

            em.persist(salles[i]);
        }

        return salles;
    }

    private int createReservations(EntityManager em, Utilisateur[] utilisateurs, Salle[] salles) {
        LocalDateTime now = LocalDateTime.now();
        int compteur = 0;

        for (int i = 0; i < 80; i++) {
            int jourOffset = random.nextInt(60); // 0-59 jours
            int heureDebut = 8 + random.nextInt(8); // 8h-15h
            int duree = 1 + random.nextInt(3); // 1-3 heures

            LocalDateTime dateDebut = now.plusDays(jourOffset)
                    .withHour(heureDebut)
                    .withMinute(0)
                    .withSecond(0);
            LocalDateTime dateFin = dateDebut.plusHours(duree);

            Utilisateur utilisateur = utilisateurs[random.nextInt(utilisateurs.length)];
            Salle salle = salles[random.nextInt(salles.length)];

            Reservation reservation = new Reservation(dateDebut, dateFin, motifs[random.nextInt(motifs.length)]);

            int statutRandom = random.nextInt(10);
            if (statutRandom < 7) {
                reservation.setStatut(StatutReservation.CONFIRMEE);
            } else if (statutRandom < 9) {
                reservation.setStatut(StatutReservation.EN_ATTENTE);
            } else {
                reservation.setStatut(StatutReservation.ANNULEE);
            }

            utilisateur.addReservation(reservation);
            salle.addReservation(reservation);

            em.persist(reservation);
            compteur++;
        }

        return compteur;
    }
}