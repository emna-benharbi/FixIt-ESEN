package tn.esen.fixit.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tn.esen.fixit.dao.CommentaireDao;
import tn.esen.fixit.dao.EquipementDao;
import tn.esen.fixit.dao.InterventionDao;
import tn.esen.fixit.dao.TicketDao;
import tn.esen.fixit.dao.UtilisateurDao;
import tn.esen.fixit.model.Commentaire;
import tn.esen.fixit.model.Equipement;
import tn.esen.fixit.model.Intervention;
import tn.esen.fixit.model.Priorite;
import tn.esen.fixit.model.StatutTicket;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.TypeEquipement;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.Validator;
import java.time.format.DateTimeParseException;
/** Règles de gestion de l'espace demandeur. */
public class DemandeurTicketService {

    public static final String MSG_NON_MODIFIABLE =
            "Ce ticket ne peut plus être modifié : il est déjà pris en charge.";

    private static final Set<String> URGENCES = Set.of("BLOQUANT", "ELEVEE", "NORMALE", "FAIBLE");

    private final TicketDao ticketDao = new TicketDao();
    private final EquipementDao equipementDao = new EquipementDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final CommentaireDao commentaireDao = new CommentaireDao();
    private final InterventionDao interventionDao = new InterventionDao();

    public List<Ticket> listerParDemandeur(Long demandeurId) {
        return ticketDao.findByDemandeur(demandeurId);
    }

    public Map<String, Long> statistiques(List<Ticket> tickets) {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (StatutTicket s : StatutTicket.values()) stats.put(s.name(), 0L);
        for (Ticket t : tickets) stats.merge(t.getStatut().name(), 1L, Long::sum);
        return stats;
    }

    public List<Ticket> filtrer(List<Ticket> tickets, String statut) {
        if (statut == null || statut.isBlank()) return tickets;
        try {
            StatutTicket s = StatutTicket.valueOf(statut);
            return tickets.stream().filter(t -> t.getStatut() == s).toList();
        } catch (IllegalArgumentException e) {
            return tickets;
        }
    }

    public List<Equipement> listerEquipements() {
        return equipementDao.findAll();
    }

    /** Retourne le ticket seulement s'il appartient à ce demandeur, sinon null. */
    public Ticket detailsPourDemandeur(Long ticketId, Long demandeurId) {
        Ticket t = ticketDao.find(ticketId);
        if (t == null || t.getDemandeur() == null || !demandeurId.equals(t.getDemandeur().getId())) {
            return null;
        }
        return t;
    }

    public List<Intervention> listerInterventions(Long ticketId) {
        return interventionDao.findByTicket(ticketId);
    }

    public List<Commentaire> listerCommentaires(Long ticketId) {
        return commentaireDao.findByTicket(ticketId);
    }

    // ---------- règle de modification ----------

    /** Modifiable tant que le ticket est OUVERT et sans technicien. */
    public boolean peutEtreModifie(Ticket t) {
        return t != null && t.getStatut() == StatutTicket.OUVERT && t.getTechnicien() == null;
    }

    public Set<Long> idsModifiables(List<Ticket> tickets) {
        Set<Long> ids = new HashSet<>();
        for (Ticket t : tickets) {
            if (peutEtreModifie(t)) ids.add(t.getId());
        }
        return ids;
    }

    public String urgenceDepuis(Priorite p) {
        if (p == null) return "NORMALE";
        return switch (p) {
            case CRITIQUE -> "BLOQUANT";
            case HAUTE -> "ELEVEE";
            case MOYENNE -> "NORMALE";
            default -> "FAIBLE";
        };
    }

    // ---------- création, modification, commentaires ----------

    public Ticket creer(Long demandeurId, String equipementId, String urgence,
                        String titre, String description, String dateLimite) throws ValidationException {
        Map<String, String> errors = new LinkedHashMap<>();
        titre = Validator.clean(titre);
        description = Validator.clean(description);

        Equipement equipement = verifierSaisie(errors, equipementId, urgence, titre, description);
        LocalDateTime limite = verifierDateLimite(dateLimite, errors);
        if (!errors.isEmpty()) throw new ValidationException(errors);

        Utilisateur demandeur = utilisateurDao.find(demandeurId);
        if (demandeur == null || !"DEMANDEUR".equals(String.valueOf(demandeur.getRole()))) {
            throw new ValidationException(Map.of("general", "Ce compte ne peut pas signaler de panne."));
        }

        Ticket t = new Ticket();
        t.setTitre(titre);
        t.setDescription(description);
        t.setPriorite(prioriteDepuis(urgence));
        t.setStatut(StatutTicket.OUVERT);
        t.setDateCreation(LocalDateTime.now());
        t.setDemandeur(demandeur);
        t.setEquipement(equipement);
        t.setDateLimite(limite);
        // ticket + notifications des techniciens (actifs, bonne spécialité) : une seule transaction
        return ticketDao.createAvecNotifications(t, equipement.getType());
    }

    public void modifier(Long ticketId, Long demandeurId, String equipementId, String urgence,
                         String titre, String description, String dateLimite) throws ValidationException {
        Ticket t = detailsPourDemandeur(ticketId, demandeurId);
        if (t == null) {
            throw new ValidationException(Map.of("general", "Ticket introuvable."));
        }
        if (!peutEtreModifie(t)) {
            throw new ValidationException(Map.of("general", MSG_NON_MODIFIABLE));
        }

        Map<String, String> errors = new LinkedHashMap<>();
        titre = Validator.clean(titre);
        description = Validator.clean(description);
        Equipement equipement = verifierSaisie(errors, equipementId, urgence, titre, description);
        LocalDateTime limite = verifierDateLimite(dateLimite, errors);
        if (!errors.isEmpty()) throw new ValidationException(errors);

        TypeEquipement ancienType = t.getEquipement().getType();
        t.setTitre(titre);
        t.setDescription(description);
        t.setPriorite(prioriteDepuis(urgence));
        t.setEquipement(equipement);
        t.setDateLimite(limite);
        boolean typeChange = ancienType != equipement.getType();
        ticketDao.updateAvecNotifications(t, equipement.getType(), typeChange);
    }

    public void commenter(Long ticketId, Long auteurId, String contenu) throws ValidationException {
        contenu = Validator.clean(contenu);
        if (!Validator.between(contenu, 2, 1000)) {
            throw new ValidationException(Map.of("contenu", "Le commentaire doit contenir de 2 à 1000 caractères."));
        }
        Ticket t = detailsPourDemandeur(ticketId, auteurId);
        Utilisateur auteur = utilisateurDao.find(auteurId);
        if (t == null || auteur == null) {
            throw new ValidationException(Map.of("general", "Ticket introuvable."));
        }
        Commentaire c = new Commentaire();
        c.setContenu(contenu);
        c.setDateCreation(LocalDateTime.now());
        c.setAuteur(auteur);
        c.setTicket(t);
        commentaireDao.create(c);
    }

    // ---------- outils privés ----------

    private Equipement verifierSaisie(Map<String, String> errors, String equipementId, String urgence,
                                      String titre, String description) {
        Long eqId = Validator.parseId(equipementId);
        Equipement equipement = (eqId == null) ? null : equipementDao.find(eqId);
        if (equipement == null) errors.put("equipement", "Choisissez un équipement dans la liste.");
        if (urgence == null || !URGENCES.contains(urgence)) errors.put("urgence", "Choisissez un niveau d'urgence.");
        if (!Validator.between(titre, 5, 120)) errors.put("titre", "Le titre doit contenir de 5 à 120 caractères.");
        if (!Validator.between(description, 10, 2000)) errors.put("description", "La description doit contenir de 10 à 2000 caractères.");
        return equipement;
    }

    private Priorite prioriteDepuis(String urgence) {
        return switch (urgence) {
            case "BLOQUANT" -> Priorite.CRITIQUE;
            case "ELEVEE" -> Priorite.HAUTE;
            case "NORMALE" -> Priorite.MOYENNE;
            default -> Priorite.BASSE;
        };
    }
    private LocalDateTime verifierDateLimite(
            String dateLimite, Map<String, String> errors) {

        if (dateLimite == null || dateLimite.isBlank()) {
            errors.put("dateLimite",
                    "La date et l'heure limites sont obligatoires.");
            return null;
        }

        try {
            LocalDateTime date = LocalDateTime.parse(dateLimite);

            if (date.isBefore(LocalDateTime.now())) {
                errors.put("dateLimite",
                        "La date et l'heure limites ne peuvent pas être passées.");
                return null;
            }

            return date;
        } catch (DateTimeParseException e) {
            errors.put("dateLimite",
                    "La date ou l'heure est invalide.");
            return null;
        }
    }
}