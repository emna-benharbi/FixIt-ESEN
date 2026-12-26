
package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import tn.esen.fixit.model.Notification;
import tn.esen.fixit.model.StatutTicket;
import tn.esen.fixit.util.JpaUtil;

import java.util.List;

public class NotificationDao {

    /**
     * Crée les notifications administrateur
     * pour les tickets ayant dépassé le premier tiers.
     */
    public int creerNotificationsAutomatiques() {

        return JpaUtil.tx(em -> {

            return em.createNativeQuery(
                            "INSERT INTO notification " +
                                    "(ticket_id, message, statut, date_notification) " +
                                    "SELECT t.id, " +
                                    "'Le ticket #' || t.id || " +
                                    "' attend toujours une affectation de technicien.', " +
                                    "'ACTIVE', CURRENT_TIMESTAMP " +
                                    "FROM ticket t " +
                                    "WHERE t.statut = :statut " +
                                    "AND t.technicien_id IS NULL " +
                                    "AND t.datecreation IS NOT NULL " +
                                    "AND t.datelimite IS NOT NULL " +
                                    "AND t.datelimite > t.datecreation " +
                                    "AND CURRENT_TIMESTAMP >= " +
                                    "t.datecreation + " +
                                    "(t.datelimite - t.datecreation) / 3 " +
                                    "AND NOT EXISTS (" +
                                    "SELECT 1 FROM notification n " +
                                    "WHERE n.ticket_id = t.id" +
                                    ") " +
                                    "AND NOT EXISTS (" +
                                    "SELECT 1 FROM notification_technicien nt " +
                                    "WHERE nt.ticket_id = t.id " +
                                    "AND nt.statut = 'ACCEPTEE'" +
                                    ")"
                    )
                    .setParameter("statut", StatutTicket.OUVERT.name())
                    .executeUpdate();

        });
    }public List<Notification> trouverNotificationsActives() {
        return JpaUtil.tx(em ->
                em.createQuery(
                                "SELECT n FROM Notification n " +
                                        "JOIN FETCH n.ticket " +
                                        "WHERE n.statut = :statut " +
                                        "ORDER BY n.dateNotification DESC",
                                Notification.class
                        )
                        .setParameter("statut", "ACTIVE")
                        .getResultList()
        );
    }
    /**
     * Récupère toutes les notifications pour l'historique.
     */
    public List<Notification> trouverToutesLesNotifications() {

        return JpaUtil.tx(em ->
                em.createQuery(
                        "SELECT n FROM Notification n " +
                                "JOIN FETCH n.ticket " +
                                "ORDER BY n.dateNotification DESC",
                        Notification.class
                ).getResultList()
        );
    }
}
