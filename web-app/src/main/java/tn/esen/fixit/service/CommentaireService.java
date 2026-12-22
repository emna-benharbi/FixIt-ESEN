
package tn.esen.fixit.service;

import tn.esen.fixit.dao.CommentaireDao;
import tn.esen.fixit.dao.TicketDao;
import tn.esen.fixit.model.Commentaire;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.model.Role;
import tn.esen.fixit.service.ValidationException;

import java.util.List;

public class CommentaireService {

    private final CommentaireDao commentaireDao = new CommentaireDao();
    private final TicketDao ticketDao = new TicketDao();

    /**
     * Retourne la lettre correspondant au rôle.
     */
    private String obtenirLettre(Role role) {
        if (role == null) {
            throw new ValidationException(
                    "general", "Rôle utilisateur invalide."
            );
        }

        switch (role) {
            case DEMANDEUR:
                return "D";
            case TECHNICIEN:
                return "T";
            case ADMIN:
                return "A";
            default:
                throw new ValidationException(
                        "general", "Rôle utilisateur invalide."
                );
        }
    }

    /**
     * Vérifier que l'utilisateur peut accéder à la discussion.
     */
    private Ticket verifierAcces(Long ticketId, Utilisateur utilisateur) {

        if (ticketId == null || utilisateur == null) {
            throw new ValidationException(
                    "general", "Accès à la discussion impossible."
            );
        }

        Ticket ticket = ticketDao.find(ticketId);

        if (ticket == null) {
            throw new ValidationException(
                    "general", "Ticket introuvable."
            );
        }

        Role role = utilisateur.getRole();

        if (role == null) {
            throw new ValidationException(
                    "general", "Rôle utilisateur invalide."
            );
        }

        switch (role) {
            case ADMIN:
                break;

            case DEMANDEUR:
                if (ticket.getDemandeur() == null
                        || !ticket.getDemandeur().getId()
                        .equals(utilisateur.getId())) {
                    throw new ValidationException(
                            "general", "Vous n'avez pas accès à cette discussion."
                    );
                }
                break;

            case TECHNICIEN:
                if (ticket.getTechnicien() == null
                        || !ticket.getTechnicien().getId()
                        .equals(utilisateur.getId())) {
                    throw new ValidationException(
                            "general", "Vous n'avez pas accès à cette discussion."
                    );
                }
                break;

            default:
                throw new ValidationException(
                        "general", "Accès non autorisé."
                );
        }

        return ticket;
    }

    /**
     * Ajouter un commentaire à un ticket.
     */
    public Commentaire ajouterCommentaire(
            Long ticketId,
            Utilisateur utilisateur,
            String contenu) {

        Ticket ticket = verifierAcces(ticketId, utilisateur);

        contenu = contenu == null ? "" : contenu.trim();

        if (contenu.isEmpty()) {
            throw new ValidationException(
                    "contenu", "Le commentaire ne peut pas être vide."
            );
        }

        if (contenu.length() > 5000) {
            throw new ValidationException(
                    "contenu", "Le commentaire ne doit pas dépasser 5000 caractères."
            );
        }

        Commentaire commentaire = new Commentaire();

        commentaire.setContenu(contenu);
        commentaire.setTicket(ticket);
        commentaire.setAuteur(utilisateur);

        // L'auteur a déjà lu son propre commentaire.
        commentaire.setLectures(obtenirLettre(utilisateur.getRole()));

        return commentaireDao.create(commentaire);
    }

    /**
     * Consulter les commentaires d'un ticket.
     */
    public List<Commentaire> consulterCommentaires(
            Long ticketId,
            Utilisateur utilisateur) {

        verifierAcces(ticketId, utilisateur);

        return commentaireDao.findByTicket(ticketId);
    }

    /**
     * Compter les commentaires non lus d'un ticket.
     */
    public long compterNonLus(
            Long ticketId,
            Utilisateur utilisateur) {

        verifierAcces(ticketId, utilisateur);

        String lettre = obtenirLettre(utilisateur.getRole());

        return commentaireDao.countUnreadByTicket(
                ticketId,
                utilisateur.getId(),
                lettre
        );
    }

    /**
     * Marquer les commentaires d'un ticket comme lus.
     */
    public void marquerCommeLus(
            Long ticketId,
            Utilisateur utilisateur) {

        verifierAcces(ticketId, utilisateur);

        String lettre = obtenirLettre(utilisateur.getRole());

        commentaireDao.markAsRead(
                ticketId,
                utilisateur.getId(),
                lettre
        );
    }
}
