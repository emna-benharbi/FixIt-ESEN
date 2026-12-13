package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import tn.esen.fixit.model.*;
import tn.esen.fixit.util.JpaUtil;

public class EquipementDao {
    private static final String BASE =
            "SELECT e FROM Equipement e JOIN FETCH e.salle s JOIN FETCH s.batiment b ";
    private static final String ORDER = " ORDER BY b.nom, s.numero, e.libelle";

    public List<Equipement> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + ORDER, Equipement.class).getResultList();
        }
    }

    public List<Equipement> findBySalle(Long salleId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + "WHERE s.id = :sid" + ORDER, Equipement.class)
                    .setParameter("sid", salleId)
                    .getResultList();
        }
    }

    public Equipement find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            return em.find(Equipement.class, id);
        }
    }

    public Equipement create(Long salleId, String libelle, TypeEquipement type, String numeroSerie) {
        return JpaUtil.tx(em -> {
            Equipement e = new Equipement();
            e.setSalle(em.getReference(Salle.class, salleId));
            e.setLibelle(libelle);
            e.setType(type);
            e.setNumeroSerie(numeroSerie == null || numeroSerie.isBlank() ? null : numeroSerie.trim());
            e.setDateInstallation(LocalDate.now());
            em.persist(e);
            return e;
        });
    }

    public void updateStatut(Long id, StatutEquipement statut) {
        JpaUtil.tx(em -> {
            Equipement e = em.find(Equipement.class, id);
            if (e != null) e.setStatut(statut);
            return null;
        });
    }
    /**Nombre d'équipements d'une salle**/
    public long countBySalle(Long salleId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e WHERE e.salle.id = :sid", Long.class)
                    .setParameter("sid", salleId)
                    .getSingleResult();
        }
    }

    /**Ce numéro de série est-il déjà utilisé**/
    public boolean existsByNumeroSerie(String numeroSerie) {
        try (EntityManager em = JpaUtil.em()) {
            Long n = em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e WHERE e.numeroSerie = :ns", Long.class)
                    .setParameter("ns", numeroSerie)
                    .getSingleResult();
            return n > 0;
        }
    }
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Equipement e = em.find(Equipement.class, id);
            if (e != null) em.remove(e);
            return null;
        });
    }

    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(e) FROM Equipement e", Long.class).getSingleResult();
        }
    }

    public long countByStatut(StatutEquipement statut) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(e) FROM Equipement e WHERE e.statut = :s", Long.class)
                    .setParameter("s", statut)
                    .getSingleResult();
        }
    }
}