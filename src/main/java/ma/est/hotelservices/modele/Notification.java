package ma.est.hotelservices.modele;

/** Une notification simulée, sans envoi vers un service externe. */
public class Notification {
    private final String destinataire;
    private final String message;

    /**
     * Crée une notification simulée.
     *
     * @param destinataire destinataire de la notification
     * @param message message de la notification
     */
    public Notification(String destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
    }

    /** @return le destinataire de la notification */
    public String getDestinataire() {
        return destinataire;
    }

    /** @return le message de la notification */
    public String getMessage() {
        return message;
    }
}
