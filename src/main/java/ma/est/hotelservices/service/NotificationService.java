package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ma.est.hotelservices.modele.Notification;

/**
 * Conserve les notifications en mémoire, sans aucun envoi réel.
 */
public class NotificationService {
    private final List<Notification> notifications = new ArrayList<>();

    /**
     * Enregistre une notification simulée.
     *
     * @param destinataire destinataire de la notification
     * @param message message de la notification
     */
    public void simuler(String destinataire, String message) {
        notifications.add(new Notification(destinataire, message));
    }

    /**
     * Retourne une vue non modifiable des notifications enregistrées.
     *
     * @return une vue non modifiable des notifications enregistrées
     */
    public List<Notification> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}