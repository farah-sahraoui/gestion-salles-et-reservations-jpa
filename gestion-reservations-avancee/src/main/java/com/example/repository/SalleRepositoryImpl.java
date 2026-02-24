package com.example.repository;

import com.example.model.Salle;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class SalleRepositoryImpl implements SalleRepository {

    private EntityManager em;

    public SalleRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public void save(Salle salle) {

        em.getTransaction().begin();

        if (salle.getId() == null)
            em.persist(salle);
        else
            em.merge(salle);

        em.getTransaction().commit();
    }

    @Override
    public List<Salle> findAll() {

        return em.createQuery("SELECT s FROM Salle s", Salle.class)
                .getResultList();
    }

    @Override
    public Salle findById(Long id) {

        return em.find(Salle.class, id);
    }

    @Override
    public void delete(Salle salle) {

        em.getTransaction().begin();

        em.remove(em.contains(salle) ? salle : em.merge(salle));

        em.getTransaction().commit();
    }

    @Override
    public List<Salle> rechercherSallesDisponibles(LocalDateTime dateDebut, LocalDateTime dateFin) {

        String jpql =
                "SELECT s FROM Salle s WHERE s.id NOT IN (" +
                        "SELECT r.salle.id FROM Reservation r " +
                        "WHERE r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut)";

        return em.createQuery(jpql, Salle.class)
                .setParameter("dateDebut", dateDebut)
                .setParameter("dateFin", dateFin)
                .getResultList();
    }

    @Override
    public List<Salle> search(Map<String, Object> criteria) {

        StringBuilder jpql = new StringBuilder("SELECT s FROM Salle s WHERE 1=1");

        if (criteria.containsKey("capaciteMin"))
            jpql.append(" AND s.capacite >= :capaciteMin");

        if (criteria.containsKey("capaciteMax"))
            jpql.append(" AND s.capacite <= :capaciteMax");

        if (criteria.containsKey("batiment"))
            jpql.append(" AND s.batiment = :batiment");

        if (criteria.containsKey("etage"))
            jpql.append(" AND s.etage = :etage");

        TypedQuery<Salle> query = em.createQuery(jpql.toString(), Salle.class);

        if (criteria.containsKey("capaciteMin"))
            query.setParameter("capaciteMin", criteria.get("capaciteMin"));

        if (criteria.containsKey("capaciteMax"))
            query.setParameter("capaciteMax", criteria.get("capaciteMax"));

        if (criteria.containsKey("batiment"))
            query.setParameter("batiment", criteria.get("batiment"));

        if (criteria.containsKey("etage"))
            query.setParameter("etage", criteria.get("etage"));

        return query.getResultList();
    }

    @Override
    public long count() {

        return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class)
                .getSingleResult();
    }

    @Override
    public List<Salle> findPaginated(int page, int size) {

        int offset = (page - 1) * size;

        return em.createQuery("SELECT s FROM Salle s", Salle.class)
                .setFirstResult(offset)
                .setMaxResults(size)
                .getResultList();
    }
}