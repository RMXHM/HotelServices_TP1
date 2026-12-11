package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    @DisplayName("simuler ajoute une notification avec le bon destinataire et message")
    void simulerDoitEnregistrerNotification() {
        service.simuler("C01", "Confirmation R01");

        assertEquals(1, service.getNotifications().size());
        assertAll(
                () -> assertEquals("C01", service.getNotifications().get(0).getDestinataire()),
                () -> assertEquals("Confirmation R01", service.getNotifications().get(0).getMessage())
        );
    }

    @Test
    @DisplayName("getNotifications retourne une liste non modifiable")
    void getNotificationsDoitRetournerListeNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
    }
}
