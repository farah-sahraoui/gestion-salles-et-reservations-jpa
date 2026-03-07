package com.example.util;

import com.example.model.*;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.Arrays;
import java.util.List;

public class DatabasePopulator {

    private final EntityManagerFactory entityManagerFactory;
    private final Random randomGenerator = new Random();

    private final String[] equipmentNames = {
            "Vidéoprojecteur Full HD", "Tableau numérique interactif", "Kit téléconférence professionnel",
            "Tableau blanc effaçable", "Ensemble audio amplifié", "Micro-cravates sans fil",
            "Station de travail fixe", "Réseau sans fil haut débit", "Thermostat intelligent",
            "Multiprise avec ports USB"
    };

    public DatabasePopulator(EntityManagerFactory factory) {
        this.entityManagerFactory = factory;
    }

    public void loadSampleData() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            entityManager.getTransaction().begin();

            System.out.println("Début de l'initialisation des données...");

            Equipement[] equipements = generateEquipements(entityManager);

            Utilisateur[] profils = generateProfils(entityManager);

            Salle[] espaces = generateEspaces(entityManager, equipements);

            generateReservations(entityManager, profils, espaces);

            entityManager.getTransaction().commit();
            System.out.println("✓ Données de test générées avec succès (" +
                    LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ")");

        } catch (Exception exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            System.err.println("✗ Erreur lors de la génération des données : " + exception.getMessage());
            exception.printStackTrace();
        } finally {
            entityManager.close();
        }
    }

    private Equipement[] generateEquipements(EntityManager entityManager) {
        System.out.print("→ Installation des équipements techniques... ");

        Equipement[] equipements = new Equipement[10];
        String[] descriptions = {
                "Projecteur 3500 lumens avec compatibilité HDMI",
                "Écran tactile 75 pouces 4K",
                "Caméra 360° avec microphone intégré",
                "Surface d'écriture magnétique 180x120cm",
                "Enceintes surround 5.1 avec caisson de basse",
                "Pack de 6 micros HF",
                "Configuration i7/16Go/SSD 512Go",
                "WiFi 6E avec bande passante dédiée",
                "Contrôleur climatique programmable",
                "8 prises secteur + 4 ports USB-C"
        };

        for (int index = 0; index < equipements.length; index++) {
            equipements[index] = new Equipement(equipmentNames[index], descriptions[index]);
            equipements[index].setReference("EQ-" + (1000 + index) + "-" + (2024 + randomGenerator.nextInt(2)));
            entityManager.persist(equipements[index]);
        }

        System.out.println("[" + equipements.length + " éléments installés]");
        return equipements;
    }


    private Utilisateur[] generateProfils(EntityManager entityManager) {
        System.out.print("→ Création des comptes utilisateurs... ");

        Utilisateur[] profils = new Utilisateur[20];

        List<String> listePrenoms = Arrays.asList(
                "Alexandre", "Béatrice", "Christophe", "Delphine", "Éric", "Florence",
                "Guillaume", "Hélène", "Julien", "Karine", "Laurent", "Mélanie",
                "Nicolas", "Olivia", "Pascal", "Quentin", "Sophie", "Thierry",
                "Valérie", "William"
        );

        List<String> listeNoms = Arrays.asList(
                "Lefort", "Girard", "Morel", "Fournier", "Garnier", "Chevalier",
                "Perrin", "Rousseau", "Blanchard", "Gauthier", "Carpentier", "Meyer",
                "Legrand", "Barbier", "Giraud", "Henry", "Roussel", "Picard",
                "Lemoine", "Renard"
        );

        List<String> fonctions = Arrays.asList(
                "Chef de projet", "Analyste", "Directeur commercial", "Responsable RH",
                "Développeur", "Architecte technique", "Consultant", "Assistant",
                "Manager", "Comptable", "Juriste", "Chargé de communication",
                "Technicien support", "Formateur", "Coordinateur", "Stagiaire",
                "Directeur général", "Responsable qualité", "Ingénieur", "Attaché de direction"
        );

        for (int index = 0; index < profils.length; index++) {
            String prenom = listePrenoms.get(index);
            String nom = listeNoms.get(index);
            String email = prenom.toLowerCase() + "." + nom.toLowerCase() + "@organisation.fr";

            profils[index] = new Utilisateur(nom, prenom, email);
            profils[index].setTelephone("0" + (600000000 + randomGenerator.nextInt(100000000)));
            profils[index].setDepartement(fonctions.get(index));

            entityManager.persist(profils[index]);
        }

        System.out.println("[" + profils.length + " profils enregistrés]");
        return profils;
    }


    private Salle[] generateEspaces(EntityManager entityManager, Equipement[] equipements) {
        System.out.print("→ Configuration des espaces de travail... ");

        Salle[] espaces = new Salle[15];
        String[] zones = {"Nord", "Est", "Sud", "Ouest", "Central"};
        String[] types = {"Réunion", "Formation", "Conférence", "Atelier", "Brainstorming"};

        for (int idx = 0; idx < 5; idx++) {
            espaces[idx] = new Salle("Bureau " + types[idx % 5] + " " + (idx + 1), 8 + idx * 2);
            espaces[idx].setDescription("Espace modulable pour réunions administratives");
            espaces[idx].setBatiment("Tour Administrative");
            espaces[idx].setEtage((idx % 4) + 2);

            List<Equipement> equipBase = Arrays.asList(equipements[3], equipements[7], equipements[9]);
            for (Equipement equip : equipBase) {
                espaces[idx].addEquipement(equip);
            }

            if (idx % 2 == 0) espaces[idx].addEquipement(equipements[0]);
            if (idx % 3 == 0) espaces[idx].addEquipement(equipements[4]);

            entityManager.persist(espaces[idx]);
        }

        for (int idx = 5; idx < 10; idx++) {
            espaces[idx] = new Salle("Lab " + (idx - 4), 15 + (idx - 5) * 3);
            espaces[idx].setDescription("Laboratoire de formation technique");
            espaces[idx].setBatiment("Bâtiment Technique");
            espaces[idx].setEtage((idx % 3) + 1);

            List<Equipement> equipTech = Arrays.asList(equipements[0], equipements[3], equipements[6], equipements[7], equipements[9]);
            for (Equipement equip : equipTech) {
                espaces[idx].addEquipement(equip);
            }

            if (idx % 2 == 0) espaces[idx].addEquipement(equipements[1]);
            if (idx % 3 == 0) espaces[idx].addEquipement(equipements[2]);

            entityManager.persist(espaces[idx]);
        }

        for (int idx = 10; idx < 15; idx++) {
            espaces[idx] = new Salle("Executive Room " + (idx - 9), 30 + (idx - 10) * 5);
            espaces[idx].setDescription("Salle prestige pour réunions stratégiques");
            espaces[idx].setBatiment("Direction Générale");
            espaces[idx].setEtage((idx % 3) + 4);

            List<Equipement> equipPrestige = Arrays.asList(
                    equipements[0], equipements[1], equipements[2], equipements[4],
                    equipements[5], equipements[7], equipements[8], equipements[9]
            );
            for (Equipement equip : equipPrestige) {
                espaces[idx].addEquipement(equip);
            }

            entityManager.persist(espaces[idx]);
        }

        System.out.println("[" + espaces.length + " espaces configurés]");
        return espaces;
    }

    private void generateReservations(EntityManager entityManager, Utilisateur[] profils, Salle[] espaces) {
        System.out.print("→ Planification des réservations... ");

        LocalDateTime dateReference = LocalDateTime.now();
        String[] libelles = {
                "Point hebdomadaire", "Recrutement candidat", "Session certification",
                "Négociation client", "Séance créative", "Revue de projet",
                "Séminaire annuel", "Workshop technique", "Formation sécurité",
                "Comité stratégique", "Démonstration client"
        };

        String[] statutsPossibles = {"CONFIRMEE", "EN_ATTENTE", "ANNULEE", "TERMINEE"};
        double[] probabilites = {0.60, 0.15, 0.10, 0.15}; // 60% confirmées, etc.

        int compteur = 0;
        for (int iteration = 0; iteration < 100; iteration++) {
            int decalageJours = randomGenerator.nextInt(120); // 0-119 jours
            int heureDepart = 9 + randomGenerator.nextInt(8); // 9h-16h
            int dureeSession = 1 + randomGenerator.nextInt(4); // 1-4 heures

            LocalDateTime debut = dateReference.plusDays(decalageJours)
                    .withHour(heureDepart)
                    .withMinute(randomGenerator.nextInt(4) * 15) // 0,15,30,45
                    .withSecond(0);
            LocalDateTime fin = debut.plusHours(dureeSession);

            if (debut.isBefore(dateReference.minusDays(1))) {
                continue;
            }

            Utilisateur organisateur = profils[randomGenerator.nextInt(profils.length)];
            Salle lieu = espaces[randomGenerator.nextInt(espaces.length)];

            Reservation planning = new Reservation(debut, fin, libelles[randomGenerator.nextInt(libelles.length)]);

            double tirage = randomGenerator.nextDouble();
            double cumul = 0.0;
            for (int s = 0; s < statutsPossibles.length; s++) {
                cumul += probabilites[s];
                if (tirage <= cumul) {
                    planning.setStatut(StatutReservation.valueOf(statutsPossibles[s]));
                    break;
                }
            }
            organisateur.addReservation(planning);
            lieu.addReservation(planning);

            entityManager.persist(planning);
            compteur++;
        }

        System.out.println("[" + compteur + " créneaux réservés]");
    }
}
