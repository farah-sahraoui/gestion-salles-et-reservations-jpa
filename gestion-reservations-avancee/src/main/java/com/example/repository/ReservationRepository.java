package com.example.repository;

import com.example.model.*;
import com.example.model.Reservation;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

public class ReservationRepository {

    private final EntityManagerFactory emf;

    public ReservationRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Reservation findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Reservation.class, id);
        } finally {
            em.close();
        }
    }

    public List<Reservation> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r ORDER BY r.dateDebut DESC", Reservation.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Reservation save(Reservation reservation) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            if (reservation.getId() == null) {
                em.persist(reservation);
            } else {
                reservation = em.merge(reservation);
            }

            em.getTransaction().commit();
            return reservation;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la sauvegarde de la réservation", e);
        } finally {
            em.close();
        }
    }
    public void delete(Reservation reservation) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Reservation reservationToDelete = em.contains(reservation) ? reservation : em.merge(reservation);
            em.remove(reservationToDelete);

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la suppression de la réservation", e);
        } finally {
            em.close();
        }
    }

    public List<Reservation> findBySalle(Salle salle) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.salle = :salle ORDER BY r.dateDebut DESC",
                    Reservation.class);
            query.setParameter("salle", salle);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByUtilisateur(Utilisateur utilisateur) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.utilisateur = :utilisateur ORDER BY r.dateDebut DESC",
                    Reservation.class);
            query.setParameter("utilisateur", utilisateur);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByStatut(StatutReservation statut) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.statut = :statut ORDER BY r.dateDebut DESC",
                    Reservation.class);
            query.setParameter("statut", statut);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findByPeriod(LocalDateTime debut, LocalDateTime fin) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE " +
                            "(r.dateDebut BETWEEN :debut AND :fin) OR " +
                            "(r.dateFin BETWEEN :debut AND :fin) OR " +
                            "(r.dateDebut <= :debut AND r.dateFin >= :fin) " +
                            "ORDER BY r.dateDebut",
                    Reservation.class);
            query.setParameter("debut", debut);
            query.setParameter("fin", fin);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findConflictingReservations(Salle salle, LocalDateTime debut, LocalDateTime fin) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.salle = :salle AND " +
                            "r.statut != :statutAnnule AND " +
                            "((r.dateDebut BETWEEN :debut AND :fin) OR " +
                            "(r.dateFin BETWEEN :debut AND :fin) OR " +
                            "(r.dateDebut <= :debut AND r.dateFin >= :fin))",
                    Reservation.class);
            query.setParameter("salle", salle);
            query.setParameter("statutAnnule",StatutReservation.ANNULEE);
            query.setParameter("debut", debut);
            query.setParameter("fin", fin);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public long count() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findWithPagination(int page, int pageSize) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r ORDER BY r.dateDebut DESC", Reservation.class);
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findUpcomingForUser(Utilisateur utilisateur) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.utilisateur = :utilisateur " +
                            "AND r.dateDebut >= :now AND r.statut != :statutAnnule " +
                            "ORDER BY r.dateDebut",
                    Reservation.class);
            query.setParameter("utilisateur", utilisateur);
            query.setParameter("now", LocalDateTime.now());
            query.setParameter("statutAnnule", StatutReservation.ANNULEE);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Reservation> findPastForUser(Utilisateur utilisateur) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Reservation> query = em.createQuery(
                    "SELECT r FROM Reservation r WHERE r.utilisateur = :utilisateur " +
                            "AND r.dateFin < :now ORDER BY r.dateDebut DESC",
                    Reservation.class);
            query.setParameter("utilisateur", utilisateur);
            query.setParameter("now", LocalDateTime.now());
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public int updatePastReservationsStatus() {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            LocalDateTime now = LocalDateTime.now();

            int updatedCount = em.createQuery(
                            "UPDATE Reservation r SET r.statut = :nouveauStatut " +
                                    "WHERE r.dateFin < :now AND r.statut != :statutAnnule")
                    .setParameter("nouveauStatut", StatutReservation.CONFIRMEE)
                    .setParameter("now", now)
                    .setParameter("statutAnnule", StatutReservation.ANNULEE)
                    .executeUpdate();

            em.getTransaction().commit();
            return updatedCount;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la mise à jour des statuts", e);
        } finally {
            em.close();
        }
    }

    public List<Reservation> searchReservations(
            LocalDateTime dateDebutMin,
            LocalDateTime dateDebutMax,
            Salle salle,
            Utilisateur utilisateur,
           StatutReservation statut,
            String motifSubstring) {

        EntityManager em = emf.createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT r FROM Reservation r WHERE 1=1");

            if (dateDebutMin != null) {
                jpql.append(" AND r.dateDebut >= :dateDebutMin");
            }
            if (dateDebutMax != null) {
                jpql.append(" AND r.dateDebut <= :dateDebutMax");
            }
            if (salle != null) {
                jpql.append(" AND r.salle = :salle");
            }
            if (utilisateur != null) {
                jpql.append(" AND r.utilisateur = :utilisateur");
            }
            if (statut != null) {
                jpql.append(" AND r.statut = :statut");
            }
            if (motifSubstring != null && !motifSubstring.isEmpty()) {
                jpql.append(" AND LOWER(r.motif) LIKE :motifPattern");
            }

            jpql.append(" ORDER BY r.dateDebut DESC");

            TypedQuery<Reservation> query = em.createQuery(jpql.toString(), Reservation.class);

            if (dateDebutMin != null) {
                query.setParameter("dateDebutMin", dateDebutMin);
            }
            if (dateDebutMax != null) {
                query.setParameter("dateDebutMax", dateDebutMax);
            }
            if (salle != null) {
                query.setParameter("salle", salle);
            }
            if (utilisateur != null) {
                query.setParameter("utilisateur", utilisateur);
            }
            if (statut != null) {
                query.setParameter("statut", statut);
            }
            if (motifSubstring != null && !motifSubstring.isEmpty()) {
                query.setParameter("motifPattern", "%" + motifSubstring.toLowerCase() + "%");
            }

            return query.getResultList();

        } finally {
            em.close();
        }
    }
}
