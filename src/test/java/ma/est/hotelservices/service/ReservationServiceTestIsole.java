package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Partie 2 - tests unitaires isoles de ReservationService avec Mockito.
 * DisponibiliteService et NotificationService sont des doublures : leur
 * implementation reelle n'est jamais executee.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
    }

    @Test
    @DisplayName("Une réservation réussie déclenche une notification")
    void reservationReussie_declencheUneNotification() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);

        Reservation reservation = reservationService.reserver(ch101, demande, "C01");

        assertNotNull(reservation);
        verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
    }

    @Test
    @DisplayName("Une réservation refusée ne déclenche aucune notification")
    void reservationRefusee_neDeclencheAucuneNotification() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(false);

        Reservation reservation = reservationService.reserver(ch101, demande, "C01");

        assertNull(reservation);
        assertTrue(reservationService.getReservations().isEmpty());
        verify(mockNotif, never()).simuler(anyString(), anyString());
    }

    @Test
    @DisplayName("Une annulation réussie déclenche une notification d'annulation")
    void annulationReussie_declencheNotificationAnnulation() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);

        Reservation reservation = reservationService.reserver(ch101, demande, "C01");
        assertNotNull(reservation);

        boolean annulee = reservationService.annuler(reservation.getId());

        assertTrue(annulee);
        verify(mockNotif, times(2)).simuler(eq("C01"), anyString());
        verify(mockNotif, times(1)).simuler(eq("C01"), contains("annulée"));
    }
}
