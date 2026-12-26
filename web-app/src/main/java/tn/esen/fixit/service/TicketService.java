
package tn.esen.fixit.service;

import java.util.List;

import tn.esen.fixit.dao.TicketDao;
import tn.esen.fixit.dao.UtilisateurDao;

import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.StatutTicket;
import tn.esen.fixit.model.Priorite;
import tn.esen.fixit.model.Technicien;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.model.EtatUtilisateur;

public class TicketService {

    private final TicketDao ticketDao;
    private final UtilisateurDao utilisateurDao;

    public TicketService() {
        this.ticketDao = new TicketDao();
        this.utilisateurDao = new UtilisateurDao();
    }

    // Récupérer tous les tickets
    public List<Ticket> getAll() {
        return ticketDao.findAll();
    }

    // Récupérer un ticket par son identifiant
    public Ticket getById(Long id) {
        verifierId(id);

        Ticket ticket = ticketDao.find(id);

        if (ticket == null) {
            throw new ValidationException(
                    "id",
                    "Ticket introuvable."
            );
        }

        return ticket;
    }

    // Récupérer les techniciens actifs pour l'affectation
    public List<Technicien> getTechniciensActifs() {
        return utilisateurDao.findTechniciensActifs();
    }

    // Compter tous les tickets
    public long count() {
        return ticketDao.countAll();
    }

    // Compter les tickets par statut
    public long countByStatut(StatutTicket statut) {
        if (statut == null) {
            throw new ValidationException(
                    "statut",
                    "Le statut est invalide."
            );
        }

        return ticketDao.countByStatut(statut);
    }

    // Compter les tickets par priorité
    public long countByPriorite(Priorite priorite) {
        if (priorite == null) {
            throw new ValidationException(
                    "priorite",
                    "La priorité est invalide."
            );
        }

        return ticketDao.countByPriorite(priorite);
    }

    // Affecter un technicien à un ticket
    public void affecterTechnicien(Long ticketId, Long technicienId) {

        verifierId(ticketId);
        verifierId(technicienId);

        // Récupérer le ticket
        Ticket ticket = ticketDao.find(ticketId);

        if (ticket == null) {
            throw new ValidationException(
                    "ticketId",
                    "Ticket introuvable."
            );
        }

        // Vérifier que le ticket est ouvert
        if (ticket.getStatut() != StatutTicket.OUVERT) {
            throw new ValidationException(
                    "statut",
                    "Seuls les tickets ouverts peuvent être affectés à un technicien."
            );
        }

        // Récupérer l'utilisateur
        Utilisateur utilisateur = utilisateurDao.find(technicienId);

        if (!(utilisateur instanceof Technicien)) {
            throw new ValidationException(
                    "technicienId",
                    "Technicien invalide."
            );
        }

        Technicien technicien = (Technicien) utilisateur;

        // Vérifier que le technicien est actif
        if (technicien.getEtat() != EtatUtilisateur.ACTIF) {
            throw new ValidationException(
                    "technicienId",
                    "Ce technicien n'est pas actif."
            );
        }

        // Vérifier la spécialité
        if (ticket.getEquipement() == null
                || ticket.getEquipement().getType() == null
                || technicien.getSpecialite() != ticket.getEquipement().getType()) {

            throw new ValidationException(
                    "technicienId",
                    "La spécialité du technicien ne correspond pas à l'équipement."
            );
        }

        // Affecter le technicien et mettre à jour les notifications
        ticketDao.affecterTechnicienAvecNotifications(
                ticketId,
                technicienId
        );
    }

    // Clôturer un ticket déjà résolu
    public void cloturerTicket(Long ticketId) {

        // Vérifier l'identifiant et récupérer le ticket
        Ticket ticket = getById(ticketId);

        // Vérifier que le ticket est bien résolu
        if (ticket.getStatut() != StatutTicket.RESOLU) {
            throw new ValidationException(
                    "statut",
                    "Seuls les tickets résolus peuvent être clôturés."
            );
        }

        // Changer le statut
        ticket.setStatut(StatutTicket.CLOTURE);

        // Enregistrer la modification
        ticketDao.update(ticket);
    }

    // Vérifier l'identifiant
    private void verifierId(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException(
                    "id",
                    "Identifiant de ticket invalide."
            );
        }
    }
}
