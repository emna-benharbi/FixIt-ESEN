package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import tn.esen.fixit.model.InvitationAdmin;
import tn.esen.fixit.util.JpaUtil;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.model.Admin;

import java.time.LocalDateTime;

public class InvitationAdminDao {

    /**
     * Enregistrer une nouvelle invitation.
     */
    public InvitationAdmin create(InvitationAdmin invitation) {
        return JpaUtil.tx(em -> {
            em.persist(invitation);
            return invitation;
        });
    }

    /**
     * Rechercher une invitation valide par son hash.
     * Charger aussi l'utilisateur avant de fermer l'EntityManager.
     */
    public InvitationAdmin findValidByTokenHash(String tokenHash) {

        try (EntityManager em = JpaUtil.em()) {

            return em.createQuery(
                            "SELECT i FROM InvitationAdmin i " +
                                    "JOIN FETCH i.utilisateur " +
                                    "WHERE i.tokenHash = :tokenHash " +
                                    "AND i.dateExpiration > :maintenant " +
                                    "AND i.dateUtilisation IS NULL",
                            InvitationAdmin.class
                    )
                    .setParameter("tokenHash", tokenHash)
                    .setParameter("maintenant", LocalDateTime.now())
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        }
    }

    /**
     * Invalider les anciennes invitations non utilisées.
     */
    public void invalidatePrevious(Long utilisateurId) {

        JpaUtil.tx(em -> {

            em.createQuery(
                            "UPDATE InvitationAdmin i " +
                                    "SET i.dateUtilisation = :maintenant " +
                                    "WHERE i.utilisateur.id = :utilisateurId " +
                                    "AND i.dateUtilisation IS NULL"
                    )
                    .setParameter("maintenant", LocalDateTime.now())
                    .setParameter("utilisateurId", utilisateurId)
                    .executeUpdate();

            return null;
        });
    }

    /**
     * Définir le mot de passe et activer le compte
     * en consommant l'invitation dans une seule transaction.
     *
     * @param tokenHash hash SHA-256 du token reçu
     * @param nouveauHashMotDePasse hash BCrypt du nouveau mot de passe
     * @return true si l'invitation a été utilisée avec succès
     */
    public boolean activerCompteAvecInvitation(
            String tokenHash,
            String nouveauHashMotDePasse) {

        return JpaUtil.tx(em -> {

            InvitationAdmin invitation = em.createQuery(
                            "SELECT i FROM InvitationAdmin i " +
                                    "JOIN FETCH i.utilisateur " +
                                    "WHERE i.tokenHash = :tokenHash " +
                                    "AND i.dateExpiration > :maintenant " +
                                    "AND i.dateUtilisation IS NULL",
                            InvitationAdmin.class
                    )
                    .setParameter("tokenHash", tokenHash)
                    .setParameter("maintenant", LocalDateTime.now())
                    .setLockMode(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

            if (invitation == null) {
                return false;
            }

            Utilisateur utilisateur = invitation.getUtilisateur();

            // Vérifier qu'il s'agit bien d'un administrateur inactif.
            if (!(utilisateur instanceof tn.esen.fixit.model.Admin)
                    || utilisateur.getEtat()
                    != tn.esen.fixit.model.EtatUtilisateur.INACTIF) {
                return false;
            }

            // Enregistrer le hash BCrypt et activer le compte.
            utilisateur.setMotDePasse(nouveauHashMotDePasse);
            utilisateur.setEtat(
                    tn.esen.fixit.model.EtatUtilisateur.ACTIF
            );

            // Consommer définitivement l'invitation.
            invitation.setDateUtilisation(LocalDateTime.now());

            return true;
        });
    }

    /**
     * Créer un administrateur et son invitation
     * dans une seule transaction.
     */
    public Admin createAdminWithInvitation(
            Admin admin,
            InvitationAdmin invitation) {

        return JpaUtil.tx(em -> {

            em.persist(admin);

            invitation.setUtilisateur(admin);

            em.persist(invitation);

            return admin;
        });
    }
    /**
     * Remplacer les anciennes invitations par une nouvelle
     * dans une seule transaction.
     */
    public void remplacerInvitation(
            Long utilisateurId,
            InvitationAdmin nouvelleInvitation) {

        JpaUtil.tx(em -> {

            Utilisateur utilisateur = em.find(
                    Utilisateur.class,
                    utilisateurId,
                    jakarta.persistence.LockModeType.PESSIMISTIC_WRITE
            );

            if (!(utilisateur instanceof Admin)
                    || utilisateur.getEtat() != tn.esen.fixit.model.EtatUtilisateur.INACTIF) {
                throw new IllegalStateException(
                        "Cet administrateur n'existe pas ou n'est pas inactif."
                );
            }

            LocalDateTime maintenant = LocalDateTime.now();

            em.createQuery(
                            "UPDATE InvitationAdmin i " +
                                    "SET i.dateUtilisation = :maintenant " +
                                    "WHERE i.utilisateur.id = :utilisateurId " +
                                    "AND i.dateUtilisation IS NULL"
                    )
                    .setParameter("maintenant", maintenant)
                    .setParameter("utilisateurId", utilisateurId)
                    .executeUpdate();

            nouvelleInvitation.setUtilisateur(utilisateur);
            em.persist(nouvelleInvitation);

            return null;
        });
    }

}
