package com.example.util;

import com.example.model.Salle;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class PerformanceReport {

    private final EntityManagerFactory entityManagerFactory;
    private final Map<String, MesurePerformance> mesures = new HashMap<>();
    private static final DateTimeFormatter formatFichier = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter formatAffichage = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public PerformanceReport(EntityManagerFactory emf) {
        this.entityManagerFactory = emf;
    }

    public void executerTestsPerformance() {
        System.out.println("\n" + ligne('=', 60));
        System.out.println("  ANALYSE DES PERFORMANCES DE L'APPLICATION");
        System.out.println(ligne('=', 60));
        System.out.println("Début : " + LocalDateTime.now().format(formatAffichage));
        System.out.println(ligne('-', 60));

        reinitialiserStatistiques();

        mesurerPerformance("Recherche de disponibilité", () -> {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                LocalDateTime debut = LocalDateTime.now().plusDays(2);
                LocalDateTime fin = debut.plusHours(3);

                return em.createQuery(
                                "SELECT DISTINCT s FROM Salle s WHERE NOT EXISTS " +
                                        "(SELECT r FROM Reservation r WHERE r.salle = s " +
                                        "AND ((r.dateDebut <= :fin AND r.dateFin >= :debut)))")
                        .setParameter("debut", debut)
                        .setParameter("fin", fin)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        mesurerPerformance("Filtrage multicritères", () -> {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                return em.createQuery(
                                "SELECT s FROM Salle s " +
                                        "WHERE s.capacite >= :capacite " +
                                        "AND s.batiment = :batiment " +
                                        "AND s.etage >= :etage")
                        .setParameter("capacite", 20)
                        .setParameter("batiment", "Bâtiment B")
                        .setParameter("etage", 1)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        mesurerPerformance("Pagination des résultats", () -> {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                return em.createQuery("SELECT s FROM Salle s ORDER BY s.nom")
                        .setFirstResult(0)
                        .setMaxResults(15)
                        .getResultList();
            } finally {
                em.close();
            }
        });
        mesurerPerformance("Accès répétés avec cache", () -> {
            Object resultat = null;
            for (int iteration = 0; iteration < 50; iteration++) {
                EntityManager em = entityManagerFactory.createEntityManager();
                try {
                    resultat = em.find(Salle.class, 1L + (iteration % 10));
                } finally {
                    em.close();
                }
            }
            return resultat;
        });

        mesurerPerformance("Chargement avec relations", () -> {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                return em.createQuery(
                                "SELECT s FROM Salle s LEFT JOIN FETCH s.equipements " +
                                        "WHERE s.capacite > :capacite", Salle.class)
                        .setParameter("capacite", 15)
                        .getResultList();
            } finally {
                em.close();
            }
        });

        mesurerPerformance("Agrégation de données", () -> {
            EntityManager em = entityManagerFactory.createEntityManager();
            try {
                return em.createQuery(
                                "SELECT s.batiment, AVG(s.capacite), COUNT(s) " +
                                        "FROM Salle s GROUP BY s.batiment")
                        .getResultList();
            } finally {
                em.close();
            }
        });

        System.out.println(ligne('-', 60));
        System.out.println("Fin : " + LocalDateTime.now().format(formatAffichage));
        System.out.println(ligne('=', 60));

        genererRapport();
    }

    private void mesurerPerformance(String nomTest, Supplier<?> fonctionTest) {
        System.out.print("\n Test : " + nomTest + "... ");

        reinitialiserStatistiques();

        long debut = System.currentTimeMillis();
        Object resultat = fonctionTest.get();
        long fin = System.currentTimeMillis();
        long dureeExecution = fin - debut;

        Session session = entityManagerFactory.createEntityManager().unwrap(Session.class);
        Statistics stats = session.getSessionFactory().getStatistics();

        MesurePerformance mesure = new MesurePerformance();
        mesure.dureeExecution = dureeExecution;
        mesure.nombreRequetes = stats.getQueryExecutionCount();
        mesure.entitesChargees = stats.getEntityLoadCount();
        mesure.hitsCache = stats.getSecondLevelCacheHitCount();
        mesure.missCache = stats.getSecondLevelCacheMissCount();
        mesure.insertions = stats.getEntityInsertCount();
        mesure.misesAJour = stats.getEntityUpdateCount();

        if (resultat instanceof java.util.Collection) {
            mesure.tailleResultat = ((java.util.Collection<?>) resultat).size();
        } else {
            mesure.tailleResultat = (resultat != null) ? 1 : 0;
        }

        mesures.put(nomTest, mesure);

        System.out.println(" terminé en " + dureeExecution + "ms");
        System.out.println("   → Requêtes : " + mesure.nombreRequetes);
        System.out.println("   → Cache : " + mesure.hitsCache + " hits / " + mesure.missCache + " miss");
    }

    private void reinitialiserStatistiques() {
        Session session = entityManagerFactory.createEntityManager().unwrap(Session.class);
        Statistics stats = session.getSessionFactory().getStatistics();
        stats.clear();
    }

    private void genererRapport() {
        String nomFichier = "rapport_performance_" + LocalDateTime.now().format(formatFichier) + ".txt";

        try (PrintWriter writer = new PrintWriter(new FileWriter(nomFichier))) {
            writer.println("╔" + ligne('═', 78) + "╗");
            writer.println("║                 RAPPORT D'ANALYSE DES PERFORMANCES                 ║");
            writer.println("╠" + ligne('═', 78) + "╣");
            writer.println("║ Date : " + padDroite(LocalDateTime.now().format(formatAffichage), 60) + "║");
            writer.println("║ Contexte : Application de gestion de réservations                   ║");
            writer.println("╚" + ligne('═', 78) + "╝");
            writer.println();

            writer.println(ligne('─', 98));
            writer.printf("│ %-30s │ %-8s │ %-8s │ %-8s │ %-8s │ %-8s │%n",
                    "Test", "Temps(ms)", "Requêtes", "Entités", "Cache hits", "Cache miss");
            writer.println(ligne('─', 98));

            for (Map.Entry<String, MesurePerformance> entry : mesures.entrySet()) {
                MesurePerformance m = entry.getValue();
                writer.printf("│ %-30s │ %-8d │ %-8d │ %-8d │ %-8d │ %-8d │%n",
                        tronquer(entry.getKey(), 30),
                        m.dureeExecution,
                        m.nombreRequetes,
                        m.entitesChargees,
                        m.hitsCache,
                        m.missCache);
            }

            writer.println(ligne('─', 98));
            writer.println();

            writer.println("┌" + ligne('─', 50) + "┐");
            writer.println("│           ANALYSE DÉTAILLÉE DES RÉSULTATS           │");
            writer.println("├" + ligne('─', 50) + "┤");

            for (Map.Entry<String, MesurePerformance> entry : mesures.entrySet()) {
                MesurePerformance m = entry.getValue();
                writer.println("│ " + padDroite(entry.getKey() + ":", 48) + " │");

                long totalCache = m.hitsCache + m.missCache;
                double ratioCache = totalCache > 0 ? (double) m.hitsCache / totalCache * 100 : 0;

                writer.println("│   • Temps d'exécution : " + padGauche(m.dureeExecution + " ms", 30) + " │");
                writer.println("│   • Requêtes SQL : " + padGauche(m.nombreRequetes + "", 33) + " │");
                writer.println("│   • Entités chargées : " + padGauche(m.entitesChargees + "", 31) + " │");
                writer.println("│   • Ratio de cache : " + padGauche(String.format("%.1f%%", ratioCache), 32) + " │");
                writer.println("│   • Taille résultat : " + padGauche(m.tailleResultat + " élément(s)", 31) + " │");
                writer.println("├" + ligne('─', 50) + "┤");
            }
            writer.println("│" + padCentre("RECOMMANDATIONS", 50) + "│");
            writer.println("├" + ligne('─', 50) + "┤");

            boolean besoinOptimisationCache = mesures.values().stream()
                    .anyMatch(m -> m.hitsCache < m.missCache && m.nombreRequetes > 3);

            boolean besoinOptimisationRequetes = mesures.values().stream()
                    .anyMatch(m -> m.dureeExecution > 400 || m.nombreRequetes > 8);

            if (besoinOptimisationCache) {
                writer.println("│ • OPTIMISATION DU CACHE :                       │");
                writer.println("│   - Activer le cache de second niveau            │");
                writer.println("│   - Configurer les stratégies d'éviction         │");
                writer.println("│   - Utiliser @Cacheable sur les entités chaudes  │");
            } else {
                writer.println("│ ✓ Cache : Bonne efficacité détectée              │");
            }

            if (besoinOptimisationRequetes) {
                writer.println("│ • OPTIMISATION DES REQUÊTES :                    │");
                writer.println("│   - Vérifier les index manquants                 │");
                writer.println("│   - Utiliser JOIN FETCH pour les relations       │");
                writer.println("│   - Éviter les problèmes N+1                     │");
            } else {
                writer.println("│ ✓ Requêtes : Performance satisfaisante           │");
            }

            writer.println("│ • RECOMMANDATIONS GÉNÉRALES :                     │");
            writer.println("│   - Mettre en place un monitoring continu         │");
            writer.println("│   - Planifier des analyses régulières             │");
            writer.println("│   - Documenter les évolutions de performance      │");

            writer.println("└" + ligne('─', 50) + "┘");

            System.out.println("\n Rapport généré : " + nomFichier);

        } catch (IOException e) {
            System.err.println(" Erreur lors de la génération du rapport : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static class MesurePerformance {
        long dureeExecution;
        long nombreRequetes;
        long entitesChargees;
        long hitsCache;
        long missCache;
        long insertions;
        long misesAJour;
        int tailleResultat;
    }


    private String ligne(char c, int longueur) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < longueur; i++) {
            sb.append(c);
        }
        return sb.toString();
    }

    private String padDroite(String texte, int longueur) {
        if (texte.length() >= longueur) return texte.substring(0, longueur);
        StringBuilder sb = new StringBuilder(texte);
        while (sb.length() < longueur) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private String padGauche(String texte, int longueur) {
        if (texte.length() >= longueur) return texte.substring(0, longueur);
        StringBuilder sb = new StringBuilder();
        while (sb.length() + texte.length() < longueur) {
            sb.append(' ');
        }
        sb.append(texte);
        return sb.toString();
    }

    private String padCentre(String texte, int longueur) {
        if (texte.length() >= longueur) return texte.substring(0, longueur);
        int espaces = longueur - texte.length();
        int avant = espaces / 2;
        int apres = espaces - avant;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < avant; i++) sb.append(' ');
        sb.append(texte);
        for (int i = 0; i < apres; i++) sb.append(' ');
        return sb.toString();
    }

    private String tronquer(String texte, int max) {
        if (texte.length() <= max) return texte;
        return texte.substring(0, max - 3) + "...";
    }

    public static void main(String[] args) {

        System.out.println("Utilisez cette classe depuis votre application :");
        System.out.println("  PerformanceReport report = new PerformanceReport(emf);");
        System.out.println("  report.executerTestsPerformance();");
    }
}
