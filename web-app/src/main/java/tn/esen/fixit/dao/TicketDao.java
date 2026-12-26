package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;

import jakarta.persistence.LockModeType;
import tn.esen.fixit.model.*;
import tn.esen.fixit.util.JpaUtil;

public class TicketDao {
    /** Charge le ticket avec tout ce que les pages affichent (évite LazyInitializationException). */
    private static final String BASE =
            "SELECT t FROM Ticket t " +
                    "JOIN FETCH t.equipement e JOIN FETCH e.salle s JOIN FETCH s.batiment b " +
                    "JOIN FETCH t.demandeur LEFT JOIN FETCH t.technicien ";
    private static final String ORDER = " ORDER BY t.dateCreation DESC";

    /** Consulter tous les tickets (les plus récents d'abord). */
    public List<Ticket> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + ORDER, Ticket.class).getResultList();
        }
    }

    /** Rechercher un ticket par son identifiant (retourne null si introuvable). */
    public Ticket find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            List<Ticket> r = em.createQuery(BASE + "WHERE t.id = :id", Ticket.class)
                    .setParameter("id", id)
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        }
    }

    /** Modifier un ticket (charger avec find, modifier les champs, puis appeler update). */
    public void update(Ticket ticket) {
        JpaUtil.tx(em -> {
            em.merge(ticket);
            return null;
        });
    }

    /** Compter tous les tickets. */
    public long countAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(t) FROM Ticket t", Long.class).getSingleResult();
        }
    }

    /** Compter les tickets selon leur statut. */
    public long countByStatut(StatutTicket statut) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(t) FROM Ticket t WHERE t.statut = :s", Long.class)
                    .setParameter("s", statut)
                    .getSingleResult();
        }
    }

    /**
     * Consulter les tickets destinés au technicien : ceux dont l'équipement est du type
     * de sa spécialité. Un technicien sans spécialité ne voit aucun ticket.
     */
    public List<Ticket> findForTechnicien(Long technicienId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            BASE + "WHERE t.technicien.id = :tid" + ORDER,
                            Ticket.class)
                    .setParameter("tid", technicienId)
                    .getResultList();
        }
    }

    // ---- Méthodes supplémentaires (utiles à l'espace demandeur et aux statistiques) ----

    /** Ajouter un ticket (equipement et demandeur doivent être renseignés avec leur id). */
    public Ticket create(Ticket ticket) {
        return JpaUtil.tx(em -> {
            ticket.setEquipement(em.getReference(Equipement.class, ticket.getEquipement().getId()));
            ticket.setDemandeur(em.getReference(Utilisateur.class, ticket.getDemandeur().getId()));
            if (ticket.getTechnicien() != null) {
                ticket.setTechnicien(em.getReference(Utilisateur.class, ticket.getTechnicien().getId()));
            }
            em.persist(ticket);
            return ticket;
        });
    }
    /** Vérifier si un équipement est associé à au moins un ticket */
    public boolean existsByEquipement(Long equipementId) {
        try (EntityManager em = JpaUtil.em()) {
            Long count = em.createQuery(
                            "SELECT COUNT(t) FROM Ticket t WHERE t.equipement.id = :id",
                            Long.class
                    )
                    .setParameter("id", equipementId)
                    .getSingleResult();

            return count > 0;
        }
    }
    /** Consulter les tickets d'un demandeur. */
    public List<Ticket> findByDemandeur(Long demandeurId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(BASE + "WHERE t.demandeur.id = :did" + ORDER, Ticket.class)
                    .setParameter("did", demandeurId)
                    .getResultList();
        }
    }

    /** Compter les tickets selon leur priorité (statistique du tableau de bord). */
    public long countByPriorite(Priorite priorite) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(t) FROM Ticket t WHERE t.priorite = :p", Long.class)
                    .setParameter("p", priorite)
                    .getSingleResult();
        }
    }

    /** Supprimer un ticket (échoue si des interventions ou commentaires y sont rattachés). */
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Ticket t = em.find(Ticket.class, id);
            if (t != null) em.remove(t);
            return null;
        });
    }
    /** Ajoute le ticket ET notifie les techniciens actifs de la bonne spécialité (une seule transaction). */
    public Ticket createAvecNotifications(Ticket ticket, TypeEquipement typePanne) {
        return JpaUtil.tx(em -> {
            ticket.setEquipement(em.getReference(Equipement.class, ticket.getEquipement().getId()));
            ticket.setDemandeur(em.getReference(Utilisateur.class, ticket.getDemandeur().getId()));
            em.persist(ticket);
            em.flush();
            notifierTechniciens(em, ticket.getId(), typePanne);
            return ticket;
        });
    }
    /** Modifie le ticket ; si le type d'équipement change, les notifications sont renvoyées aux bons techniciens. */
    public void updateAvecNotifications(Ticket ticket, TypeEquipement nouveauType, boolean typeChange) {
        JpaUtil.tx(em -> {
            em.merge(ticket);
            if (typeChange) {
                em.createNativeQuery(
                                "UPDATE notification_technicien "
                                        + "SET statut = 'ANNULEE', date_traitement = CURRENT_TIMESTAMP "
                                        + "WHERE ticket_id = :tid AND statut = 'EN_ATTENTE'")
                        .setParameter("tid", ticket.getId())
                        .executeUpdate();
                notifierTechniciens(em, ticket.getId(), nouveauType);
            }
            return null;
        });
    }
    /** Une notification EN_ATTENTE pour chaque technicien ACTIF dont la spécialité correspond à la panne. */
    private void notifierTechniciens(EntityManager em, Long ticketId, TypeEquipement typePanne) {
        List<Long> techniciens = em.createQuery(
                        "SELECT t.id FROM Technicien t WHERE t.etat = :etat AND t.specialite = :spec", Long.class)
                .setParameter("etat", EtatUtilisateur.ACTIF)
                .setParameter("spec", typePanne)
                .getResultList();
        for (Long technicienId : techniciens) {
            em.createNativeQuery(
                            "INSERT INTO notification_technicien (ticket_id, technicien_id) VALUES (:tid, :uid) "
                                    + "ON CONFLICT (ticket_id, technicien_id) DO UPDATE "
                                    + "SET statut = 'EN_ATTENTE', date_envoi = CURRENT_TIMESTAMP, date_traitement = NULL "
                                    + "WHERE notification_technicien.statut = 'ANNULEE'")
                    .setParameter("tid", ticketId)
                    .setParameter("uid", technicienId)
                    .executeUpdate();
        }
    }

    public void affecterTechnicienAvecNotifications(
            Long ticketId,
            Long technicienId) {

        JpaUtil.tx(em -> {

            // 1. Récupérer le ticket dans la transaction
            Ticket ticket = em.find(
                    Ticket.class,
                    ticketId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (ticket == null) {
                throw new IllegalArgumentException("Ticket introuvable.");
            }

            // 2. Vérifier que le ticket est encore ouvert
            if (ticket.getStatut() != StatutTicket.OUVERT) {
                throw new IllegalStateException(
                        "Ce ticket n'est plus ouvert."
                );
            }

            // 3. Récupérer et vérifier le technicien
            Utilisateur utilisateur =
                    em.find(Utilisateur.class, technicienId);

            if (!(utilisateur instanceof Technicien technicien)) {
                throw new IllegalArgumentException(
                        "Technicien introuvable."
                );
            }

            if (technicien.getEtat() != EtatUtilisateur.ACTIF) {
                throw new IllegalStateException(
                        "Ce technicien n'est plus actif."
                );
            }

            // 4. Vérifier la spécialité
            if (!ticket.getEquipement().getType()
                    .equals(technicien.getSpecialite())) {
                throw new IllegalStateException(
                        "La spécialité du technicien ne correspond pas au ticket."
                );
            }

            // 5. Affecter le technicien au ticket
            ticket.setTechnicien(technicien);

            // 6. Annuler les notifications techniciens en attente
            em.createNativeQuery(
                            "UPDATE notification_technicien " +
                                    "SET statut = 'ANNULEE', " +
                                    "date_traitement = CURRENT_TIMESTAMP " +
                                    "WHERE ticket_id = :tid " +
                                    "AND statut = 'EN_ATTENTE'"
                    )
                    .setParameter("tid", ticketId)
                    .executeUpdate();

            // 7. Traiter la notification admin si elle est active
            em.createNativeQuery(
                            "UPDATE notification " +
                                    "SET statut = 'TRAITEE', " +
                                    "date_traitement = CURRENT_TIMESTAMP " +
                                    "WHERE ticket_id = :tid " +
                                    "AND statut = 'ACTIVE'"
                    )
                    .setParameter("tid", ticketId)
                    .executeUpdate();

            return null;
        });
    }


}
