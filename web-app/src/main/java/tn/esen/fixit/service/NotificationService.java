
package tn.esen.fixit.service;

import tn.esen.fixit.dao.NotificationDao;
import tn.esen.fixit.model.Notification;

import java.util.List;

public class NotificationService {

    private final NotificationDao notificationDao = new NotificationDao();

    public List<Notification> trouverNotificationsActives() {
        return notificationDao.trouverNotificationsActives();
    }

    // Historique : toutes les notifications
    public List<Notification> trouverToutesLesNotifications() {
        return notificationDao.trouverToutesLesNotifications();
    }
}
