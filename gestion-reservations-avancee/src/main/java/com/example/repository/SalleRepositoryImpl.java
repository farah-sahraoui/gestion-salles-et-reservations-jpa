package com.example.repository;

import com.example.model.Salle;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleRepositoryImpl implements SalleRepository {

    private final EntityManagerFactory emf;

    public SalleRepositoryImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Salle findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.find(Salle.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Salle> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Salle s", Salle.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Salle save(Salle salle) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (salle.getId() == null) {
                em.persist(salle);
            } else {
                salle = em.merge(salle);
            }
            em.getTransaction().commit();
            return salle;
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Salle salle) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Salle s = em.contains(salle) ? salle : em.merge(salle);
            em.remove(s);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    @Override
    public long count() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Salle> findAvailableRooms(LocalDateTime debut, LocalDateTime fin) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT DISTINCT s FROM Salle s " +
                                    "LEFT JOIN FETCH s.equipements " +  // ← Ajoutez cette ligne
                                    "WHERE s.id NOT IN (" +
                                    "SELECT r.salle.id FROM Reservation r " +
                                    "WHERE (r.dateDebut < :fin AND r.dateFin > :debut))", Salle.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Salle> searchRooms(Map<String, Object> criteres) {
        EntityManager em = emf.createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT DISTINCT s FROM Salle s " +
                            "LEFT JOIN FETCH s.equipements " +
                            "WHERE 1=1"
            );

            if (criteres.containsKey("capaciteMin")) {
                jpql.append(" AND s.capacite >= :capaciteMin");
            }
            if (criteres.containsKey("capaciteMax")) {
                jpql.append(" AND s.capacite <= :capaciteMax");
            }
            if (criteres.containsKey("batiment")) {
                jpql.append(" AND s.batiment = :batiment");
            }
            if (criteres.containsKey("etage")) {
                jpql.append(" AND s.etage = :etage");
            }
            if (criteres.containsKey("equipement")) {
                jpql.append(" AND EXISTS (SELECT e FROM s.equipements e WHERE e.id = :equipementId)");
            }

            TypedQuery<Salle> query = em.createQuery(jpql.toString(), Salle.class);

            if (criteres.containsKey("capaciteMin")) {
                query.setParameter("capaciteMin", criteres.get("capaciteMin"));
            }
            if (criteres.containsKey("capaciteMax")) {
                query.setParameter("capaciteMax", criteres.get("capaciteMax"));
            }
            if (criteres.containsKey("batiment")) {
                query.setParameter("batiment", criteres.get("batiment"));
            }
            if (criteres.containsKey("etage")) {
                query.setParameter("etage", criteres.get("etage"));
            }
            if (criteres.containsKey("equipement")) {
                query.setParameter("equipementId", criteres.get("equipement"));
            }

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Salle> findWithPagination(int page, int pageSize) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Salle s ORDER BY s.id", Salle.class)
                    .setFirstResult((page - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    @Override
    public List<Salle> findPaginated(int page, int pageSize) {
        return findWithPagination(page, pageSize);
    }

    @Override
    public int getTotalPages(int pageSize) {
        long total = count();
        return (int) Math.ceil((double) total / pageSize);
    }

}