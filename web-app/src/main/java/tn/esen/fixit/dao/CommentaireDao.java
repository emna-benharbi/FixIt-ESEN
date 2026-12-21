package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Commentaire;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

public class CommentaireDao {
    private static final String BASE = "SELECT c FROM Commentaire c JOIN FETCH c.auteur ";

    /** Consulter les commentaires d'un ticket (du plus ancien au plus récent). */
    public List<Commentaire> findByTicket(Long ticketId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + "WHERE c.ticket.id = :tid ORDER BY c.dateCreation", Commentaire.class)
                    .setParameter("tid", ticketId)
                    .getResultList();
        }
    }

    /** Rechercher un commentaire par son identifiant (retourne null si introuvable). */
    public Commentaire find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            List<Commentaire> r = em.createQuery(BASE + "WHERE c.id = :id", Commentaire.class)
                    .setParameter("id", id)
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        }
    }

    /** Ajouter un commentaire (ticket et auteur doivent être renseignés avec leur id). */
    public Commentaire create(Commentaire commentaire) {
        return JpaUtil.tx(em -> {
            commentaire.setTicket(em.getReference(Ticket.class, commentaire.getTicket().getId()));
            commentaire.setAuteur(em.getReference(Utilisateur.class, commentaire.getAuteur().getId()));
            em.persist(commentaire);
            return commentaire;
        });
    }

    /** Supprimer un commentaire. */
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Commentaire c = em.find(Commentaire.class, id);
            if (c != null) em.remove(c);
            return null;
        });
    }

    /** Compter les commentaires d'un ticket. */
    public long countByTicket(Long ticketId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(c) FROM Commentaire c WHERE c.ticket.id = :tid", Long.class)
                    .setParameter("tid", ticketId)
                    .getSingleResult();
        }
    }



}
