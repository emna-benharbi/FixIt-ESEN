
package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;

import tn.esen.fixit.model.*;
import tn.esen.fixit.util.JpaUtil;

public class EquipementDao {

    private static final String BASE =
            "SELECT e FROM Equipement e " +
                    "JOIN FETCH e.salle s " +
                    "JOIN FETCH s.batiment b ";

    private static final String ORDER =
            " ORDER BY b.nom, s.numero, e.libelle";

    // Récupérer tous les équipements
    public List<Equipement> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    BASE + ORDER, Equipement.class
            ).getResultList();
        }
    }

    // Récupérer les équipements d'une salle
    public List<Equipement> findBySalle(Long salleId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            BASE + "WHERE s.id = :sid" + ORDER,
                            Equipement.class
                    ).setParameter("sid", salleId)
                    .getResultList();
        }
    }

    // Récupérer un équipement par son identifiant
    public Equipement find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            List<Equipement> result = em.createQuery(
                            BASE + "WHERE e.id = :id",
                            Equipement.class
                    ).setParameter("id", id)
                    .getResultList();

            return result.isEmpty() ? null : result.get(0);
        }
    }

    // Ajouter un équipement
    public Equipement create(
            Long salleId,
            String libelle,
            TypeEquipement type,
            String numeroSerie
    ) {
        return JpaUtil.tx(em -> {
            Equipement e = new Equipement();

            e.setSalle(em.getReference(Salle.class, salleId));
            e.setLibelle(libelle);
            e.setType(type);
            e.setNumeroSerie(numeroSerie);
            e.setDateInstallation(LocalDate.now());

            em.persist(e);
            em.flush();

            return e;
        });
    }

    // Modifier les informations d'un équipement
    public void update(
            Long id,
            Long salleId,
            String libelle,
            TypeEquipement type,
            String numeroSerie
    ) {
        JpaUtil.tx(em -> {
            Equipement e = em.find(Equipement.class, id);

            if (e != null) {
                e.setSalle(em.getReference(Salle.class, salleId));
                e.setLibelle(libelle);
                e.setType(type);
                e.setNumeroSerie(numeroSerie);
            }

            return null;
        });
    }

    // Modifier le statut
    public void updateStatut(Long id, StatutEquipement statut) {
        JpaUtil.tx(em -> {
            Equipement e = em.find(Equipement.class, id);

            if (e != null) {
                e.setStatut(statut);
            }

            return null;
        });
    }

    // Vérifier si un numéro de série existe
    public boolean existsByNumeroSerie(String numeroSerie) {
        try (EntityManager em = JpaUtil.em()) {
            Long count = em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e " +
                                    "WHERE e.numeroSerie = :ns",
                            Long.class
                    ).setParameter("ns", numeroSerie)
                    .getSingleResult();

            return count > 0;
        }
    }

    // Vérifier si le numéro appartient à un autre équipement
    public boolean existsByNumeroSerieExceptId(
            String numeroSerie,
            Long id
    ) {
        try (EntityManager em = JpaUtil.em()) {
            Long count = em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e " +
                                    "WHERE e.numeroSerie = :ns AND e.id <> :id",
                            Long.class
                    ).setParameter("ns", numeroSerie)
                    .setParameter("id", id)
                    .getSingleResult();

            return count > 0;
        }
    }

    // Supprimer un équipement
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Equipement e = em.find(Equipement.class, id);

            if (e != null) {
                em.remove(e);
            }

            return null;
        });
    }

    // Nombre total d'équipements
    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(e) FROM Equipement e",
                    Long.class
            ).getSingleResult();
        }
    }

    // Nombre d'équipements dans une salle
    public long countBySalle(Long salleId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e " +
                                    "WHERE e.salle.id = :sid",
                            Long.class
                    ).setParameter("sid", salleId)
                    .getSingleResult();
        }
    }

    // Nombre d'équipements par statut
    public long countByStatut(StatutEquipement statut) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT COUNT(e) FROM Equipement e " +
                                    "WHERE e.statut = :statut",
                            Long.class
                    ).setParameter("statut", statut)
                    .getSingleResult();
        }
    }
}
