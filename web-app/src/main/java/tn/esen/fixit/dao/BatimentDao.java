package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.util.JpaUtil;

public class BatimentDao {
    public List<Batiment> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT b FROM Batiment b ORDER BY b.nom", Batiment.class).getResultList();
        }
    }

    public Batiment create(String nom, String description) {
        return JpaUtil.tx(em -> {
            Batiment b = new Batiment(nom, description);
            em.persist(b);
            return b;
        });
    }

    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Batiment b = em.find(Batiment.class, id);
            if (b != null) em.remove(b);
            return null;
        });
    }

    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(b) FROM Batiment b", Long.class).getSingleResult();
        }
    }
}