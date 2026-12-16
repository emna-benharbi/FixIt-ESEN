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
    /**Une salle de ce numéro existe-t-elle déjà dans ce bâtiment**/
    public boolean existsByNumero(Long batimentId, String numero) {
        try (EntityManager em = JpaUtil.em()) {
            Long n = em.createQuery(
                            "SELECT COUNT(s) FROM Salle s WHERE s.batiment.id = :bid AND UPPER(s.numero) = UPPER(:num)", Long.class)
                    .setParameter("bid", batimentId)
                    .setParameter("num", numero)
                    .getSingleResult();
            return n > 0;
        }
    }

    /**Nombre de salles d'un bâtiment**/
    public long countByBatiment(Long batimentId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT COUNT(s) FROM Salle s WHERE s.batiment.id = :bid", Long.class)
                    .setParameter("bid", batimentId)
                    .getSingleResult();
        }
    }
    /** Rechercher une salle par son identifiant, avec son bâtiment (retourne null si introuvable)**/
    public Salle find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            List<Salle> resultat = em.createQuery(
                            "SELECT s FROM Salle s JOIN FETCH s.batiment WHERE s.id = :id", Salle.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultat.isEmpty() ? null : resultat.get(0);
        }
    }
    /** Modifier une salle */
    public void update(Long id, Long batimentId, String numero, int etage) {
        JpaUtil.tx(em -> {
            Salle salle = em.find(Salle.class, id);

            if (salle != null) {
                Batiment batiment = em.getReference(Batiment.class, batimentId);

                salle.setBatiment(batiment);
                salle.setNumero(numero);
                salle.setEtage(etage);
            }

            return null;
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
