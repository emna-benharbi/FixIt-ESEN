
package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import tn.esen.fixit.model.*;
import tn.esen.fixit.util.JpaUtil;

import java.time.LocalDateTime;
import java.util.List;

public class StatistiqueDao {

    // 1. Nombre total de tickets
    public Long countTotalTickets() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(t) FROM Ticket t",
                    Long.class
            ).getSingleResult();
        }
    }

    // 2. Nombre de tickets en retard non résolus
    public Long countTicketsEnRetard() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT COUNT(t) FROM Ticket t " +
                                    "WHERE t.dateLimite < :now " +
                                    "AND t.statut NOT IN (:resolu, :cloture)",
                            Long.class
                    )
                    .setParameter("now", LocalDateTime.now())
                    .setParameter("resolu", StatutTicket.RESOLU)
                    .setParameter("cloture", StatutTicket.CLOTURE)
                    .getSingleResult();
        }
    }

    // 3. Répartition des tickets par statut
    public List<Object[]> countTicketsParStatut() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT t.statut, COUNT(t) FROM Ticket t " +
                            "GROUP BY t.statut",
                    Object[].class
            ).getResultList();
        }
    }

    // 4. Répartition des tickets par priorité
    public List<Object[]> countTicketsParPriorite() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT t.priorite, COUNT(t) FROM Ticket t " +
                            "GROUP BY t.priorite",
                    Object[].class
            ).getResultList();
        }
    }

    // 5. Répartition des équipements par statut
    public List<Object[]> countEquipementsParStatut() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT e.statut, COUNT(e) FROM Equipement e " +
                            "GROUP BY e.statut",
                    Object[].class
            ).getResultList();
        }
    }

    // 6. Top 5 des équipements les plus signalés
    public List<Object[]> top5EquipementsSignales() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT e.libelle, COUNT(t) FROM Ticket t " +
                            "JOIN t.equipement e " +
                            "GROUP BY e.id, e.libelle " +
                            "ORDER BY COUNT(t) DESC",
                    Object[].class
            ).setMaxResults(5).getResultList();
        }
    }

    // 7. Top 5 des bâtiments les plus affectés
    public List<Object[]> top5BatimentsAffectes() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT b.nom, COUNT(t) FROM Ticket t " +
                            "JOIN t.equipement e " +
                            "JOIN e.salle s " +
                            "JOIN s.batiment b " +
                            "GROUP BY b.id, b.nom " +
                            "ORDER BY COUNT(t) DESC",
                    Object[].class
            ).setMaxResults(5).getResultList();
        }
    }

    // 8. Charge de travail par technicien
    public List<Object[]> chargeTravailTechniciens() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT tech.nom, COUNT(t) FROM Ticket t " +
                            "JOIN t.technicien tech " +
                            "GROUP BY tech.id, tech.nom " +
                            "ORDER BY COUNT(t) DESC",
                    Object[].class
            ).getResultList();
        }
    }

    // 9. Nombre de tickets résolus dans les délais
    public Long countTicketsResolusDansDelai() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(t) FROM Ticket t " +
                            "WHERE t.dateResolution IS NOT NULL " +
                            "AND t.dateLimite IS NOT NULL " +
                            "AND t.dateResolution <= t.dateLimite",
                    Long.class
            ).getSingleResult();
        }
    }

    // Nombre total de tickets résolus avec une date limite
    public Long countTicketsResolusAvecDelai() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(t) FROM Ticket t " +
                            "WHERE t.dateResolution IS NOT NULL " +
                            "AND t.dateLimite IS NOT NULL",
                    Long.class
            ).getSingleResult();
        }
    }

    // 10. Dates nécessaires au calcul de la durée moyenne de résolution
    public List<Object[]> datesResolutionTickets() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT t.dateCreation, t.dateResolution " +
                            "FROM Ticket t " +
                            "WHERE t.dateResolution IS NOT NULL",
                    Object[].class
            ).getResultList();
        }
    }

    // 11. Nombre total d'interventions
    public Long countTotalInterventions() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(i) FROM Intervention i",
                    Long.class
            ).getSingleResult();
        }
    }

    // 12. Nombre d'interventions terminées
    public Long countInterventionsTerminees() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(i) FROM Intervention i " +
                            "WHERE i.dateFin IS NOT NULL",
                    Long.class
            ).getSingleResult();
        }
    }

    // 13. Nombre d'interventions en cours
    public Long countInterventionsEnCours() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(i) FROM Intervention i " +
                            "WHERE i.dateFin IS NULL",
                    Long.class
            ).getSingleResult();
        }
    }
}

