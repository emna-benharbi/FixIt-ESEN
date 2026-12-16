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
    /**Rechercher un bâtiment par son identifiant (retourne null si introuvable)**/
    public Batiment find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            return em.find(Batiment.class, id);
        }
    }
    /**Un bâtiment portant ce nom existe-t-il déjà (sans tenir compte des majuscules)**/

    public boolean existsByNom(String nom) {
        try (EntityManager em = JpaUtil.em()) {
            Long n = em.createQuery(
                            "SELECT COUNT(b) FROM Batiment b WHERE LOWER(b.nom) = LOWER(:nom)", Long.class)
                    .setParameter("nom", nom)
                    .getSingleResult();
            return n > 0;
        }
    }

    public void update(Long id, String nom, String description) {
        JpaUtil.tx(em -> {
            Batiment b = em.find(Batiment.class, id);

            if (b != null) {
                b.setNom(nom);
                b.setDescription(description);
            }

            return null;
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

    public List<Object[]> countSallesByBatiment() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT b.id, COUNT(s) " +
                            "FROM Batiment b LEFT JOIN b.salles s " +
                            "GROUP BY b.id",
                    Object[].class
            ).getResultList();
        }
    }

}