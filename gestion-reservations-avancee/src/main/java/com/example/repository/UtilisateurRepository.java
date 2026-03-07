package com.example.repository;

import com.example.model.Utilisateur;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import java.util.List;

public class UtilisateurRepository {

    private final EntityManagerFactory emf;

    public UtilisateurRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Utilisateur findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Utilisateur.class, id);
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u ORDER BY u.nom, u.prenom", Utilisateur.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Utilisateur save(Utilisateur utilisateur) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            if (false) {
                em.persist(utilisateur);
            } else {
                utilisateur = em.merge(utilisateur);
            }

            em.getTransaction().commit();
            return utilisateur;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la sauvegarde de l'utilisateur", e);
        } finally {
            em.close();
        }
    }

    public void delete(Utilisateur utilisateur) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Utilisateur utilisateurToDelete = em.contains(utilisateur) ? utilisateur : em.merge(utilisateur);
            em.remove(utilisateurToDelete);

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la suppression de l'utilisateur", e);
        } finally {
            em.close();
        }
    }


    public Utilisateur findByEmail(String email) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.email = :email", Utilisateur.class);
            query.setParameter("email", email);

            return query.getSingleResult();

        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findByNom(String nom) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE LOWER(u.nom) LIKE :nom ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            query.setParameter("nom", "%" + nom.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }


    public List<Utilisateur> findByPrenom(String prenom) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE LOWER(u.prenom) LIKE :prenom ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            query.setParameter("prenom", "%" + prenom.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }


    public List<Utilisateur> findByDepartement(String departement) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.departement = :departement ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            query.setParameter("departement", departement);
            return query.getResultList();
        } finally {
            em.close();
        }
    }


    public List<Utilisateur> findByNomEtPrenom(String nom, String prenom) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE LOWER(u.nom) = :nom AND LOWER(u.prenom) = :prenom",
                    Utilisateur.class);
            query.setParameter("nom", nom.toLowerCase());
            query.setParameter("prenom", prenom.toLowerCase());
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public Utilisateur findByTelephone(String telephone) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.telephone = :telephone", Utilisateur.class);
            query.setParameter("telephone", telephone);

            return query.getSingleResult();

        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }


    public List<Utilisateur> searchUsers(String nom, String prenom, String email, String departement) {
        EntityManager em = emf.createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT u FROM Utilisateur u WHERE 1=1");

            if (nom != null && !nom.isEmpty()) {
                jpql.append(" AND LOWER(u.nom) LIKE :nom");
            }
            if (prenom != null && !prenom.isEmpty()) {
                jpql.append(" AND LOWER(u.prenom) LIKE :prenom");
            }
            if (email != null && !email.isEmpty()) {
                jpql.append(" AND LOWER(u.email) LIKE :email");
            }
            if (departement != null && !departement.isEmpty()) {
                jpql.append(" AND u.departement = :departement");
            }

            jpql.append(" ORDER BY u.nom, u.prenom");

            TypedQuery<Utilisateur> query = em.createQuery(jpql.toString(), Utilisateur.class);

            if (nom != null && !nom.isEmpty()) {
                query.setParameter("nom", "%" + nom.toLowerCase() + "%");
            }
            if (prenom != null && !prenom.isEmpty()) {
                query.setParameter("prenom", "%" + prenom.toLowerCase() + "%");
            }
            if (email != null && !email.isEmpty()) {
                query.setParameter("email", "%" + email.toLowerCase() + "%");
            }
            if (departement != null && !departement.isEmpty()) {
                query.setParameter("departement", departement);
            }

            return query.getResultList();

        } finally {
            em.close();
        }
    }


    public long count() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findWithPagination(int page, int pageSize) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u ORDER BY u.nom, u.prenom", Utilisateur.class);
            query.setFirstResult((page - 1) * pageSize);
            query.setMaxResults(pageSize);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findUsersWithReservations() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT DISTINCT u FROM Utilisateur u JOIN u.reservations r ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findUsersWithoutReservations() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE u.reservations IS EMPTY ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }


    public List<String> findAllDepartements() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<String> query = em.createQuery(
                    "SELECT DISTINCT u.departement FROM Utilisateur u WHERE u.departement IS NOT NULL ORDER BY u.departement",
                    String.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public int updateDepartement(Long utilisateurId, String nouveauDepartement) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            int updatedCount = em.createQuery(
                            "UPDATE Utilisateur u SET u.departement = :departement WHERE u.id = :id")
                    .setParameter("departement", nouveauDepartement)
                    .setParameter("id", utilisateurId)
                    .executeUpdate();

            em.getTransaction().commit();
            return updatedCount;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de la mise à jour du département", e);
        } finally {
            em.close();
        }
    }
    public boolean emailExists(String email) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(u) FROM Utilisateur u WHERE u.email = :email", Long.class);
            query.setParameter("email", email);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }


    public boolean emailExistsForOtherUser(String email, Long currentUserId) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(u) FROM Utilisateur u WHERE u.email = :email AND u.id != :currentId",
                    Long.class);
            query.setParameter("email", email);
            query.setParameter("currentId", currentUserId);
            return query.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

    public List<Object[]> findMostActiveUsers(int limit) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Object[]> query = em.createQuery(
                    "SELECT u, SIZE(u.reservations) as nbReservations " +
                            "FROM Utilisateur u " +
                            "ORDER BY nbReservations DESC",
                    Object[].class);
            query.setMaxResults(limit);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> findAllOrdered() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u ORDER BY u.nom ASC, u.prenom ASC",
                    Utilisateur.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Utilisateur> quickSearch(String searchTerm) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Utilisateur> query = em.createQuery(
                    "SELECT u FROM Utilisateur u WHERE " +
                            "LOWER(u.nom) LIKE :term OR " +
                            "LOWER(u.prenom) LIKE :term OR " +
                            "LOWER(u.email) LIKE :term " +
                            "ORDER BY u.nom, u.prenom",
                    Utilisateur.class);
            query.setParameter("term", "%" + searchTerm.toLowerCase() + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }
}
