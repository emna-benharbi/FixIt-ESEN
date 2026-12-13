package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Intervention;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

public class InterventionDao {
    private static final String BASE =
            "SELECT i FROM Intervention i JOIN FETCH i.ticket LEFT JOIN FETCH i.technicien ";

    /** Consulter toutes les interventions (les plus récentes d'abord). */
    public List<Intervention> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + "ORDER BY i.dateDebut DESC", Intervention.class).getResultList();
        }
    }

    /** Rechercher une intervention par son identifiant (retourne null si introuvable). */
    public Intervention find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            List<Intervention> r = em.createQuery(BASE + "WHERE i.id = :id", Intervention.class)
                    .setParameter("id", id)
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        }
    }

    /** Consulter les interventions d'un ticket (de la plus ancienne à la plus récente). */
    public List<Intervention> findByTicket(Long ticketId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + "WHERE i.ticket.id = :tid ORDER BY i.dateDebut", Intervention.class)
                    .setParameter("tid", ticketId)
                    .getResultList();
        }
    }

    /** Ajouter une intervention (ticket et technicien doivent être renseignés avec leur id). */
    public Intervention create(Intervention intervention) {
        return JpaUtil.tx(em -> {
            intervention.setTicket(em.getReference(Ticket.class, intervention.getTicket().getId()));
            intervention.setTechnicien(em.getReference(Utilisateur.class, intervention.getTechnicien().getId()));
            em.persist(intervention);
            return intervention;
        });
    }

    /** Modifier une intervention. */
    public void update(Intervention intervention) {
        JpaUtil.tx(em -> {
            em.merge(intervention);
            return null;
        });
    }

    /** Supprimer une intervention. */
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Intervention i = em.find(Intervention.class, id);
            if (i != null) em.remove(i);
            return null;
        });
    }

    /** Compter les interventions. */
    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(i) FROM Intervention i", Long.class).getSingleResult();
        }
    }
}