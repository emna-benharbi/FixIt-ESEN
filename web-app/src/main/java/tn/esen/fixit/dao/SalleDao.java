package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.model.Salle;
import tn.esen.fixit.util.JpaUtil;

public class SalleDao {
    public List<Salle> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT s FROM Salle s JOIN FETCH s.batiment b ORDER BY b.nom, s.numero", Salle.class)
                    .getResultList();
        }
    }

    public List<Salle> findByBatiment(Long batimentId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT s FROM Salle s JOIN FETCH s.batiment b WHERE b.id = :bid ORDER BY s.numero", Salle.class)
                    .setParameter("bid", batimentId)
                    .getResultList();
        }
    }

    public Salle create(Long batimentId, String numero, int etage) {
        return JpaUtil.tx(em -> {
            Salle s = new Salle();
            s.setBatiment(em.getReference(Batiment.class, batimentId));
            s.setNumero(numero);
            s.setEtage(etage);
            em.persist(s);
            return s;
        });
    }

    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Salle s = em.find(Salle.class, id);
            if (s != null) em.remove(s);
            return null;
        });
    }

    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(s) FROM Salle s", Long.class).getSingleResult();
        }
    }
}
