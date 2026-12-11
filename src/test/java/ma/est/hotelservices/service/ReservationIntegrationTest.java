package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Partie 3 - test d'integration reel de ReservationService, DisponibiliteService
 * et NotificationService. Aucune doublure n'est utilisee ici.
 */
class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    @DisplayName("Un conflit entre deux clients bloque la seconde réservation")
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    @DisplayName("L'annulation libère la chambre pour un autre client")
    void annulationLibereLaChambre_pourUnAutreClient() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1);
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));

        boolean annulee = reservationService.annuler(r1.getId());
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertAll(
                () -> assertTrue(annulee),
                () -> assertNotNull(r2),
                () -> assertEquals("C02", r2.getIdClient()),
                () -> assertTrue(reservationService.getReservations().contains(r2)),
                () -> assertEquals(3, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("La consultation client filtre uniquement ses réservations")
    void consultationClient_filtreUniquementSesReservations() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 2);

        Reservation r1 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 10),
                        LocalDate.of(2027, 7, 12), 2), "C01");
        Reservation r2 = reservationService.reserver(ch102,
                new Demande(LocalDate.of(2027, 7, 20),
                        LocalDate.of(2027, 7, 22), 2), "C01");
        Reservation r3 = reservationService.reserver(ch101,
                new Demande(LocalDate.of(2027, 7, 15),
                        LocalDate.of(2027, 7, 17), 2), "C02");

        List<Reservation> reservationsC01 = reservationService.consulterParClient("C01");
        List<Reservation> reservationsC02 = reservationService.consulterParClient("C02");

        assertAll(
                () -> assertNotNull(r1),
                () -> assertNotNull(r2),
                () -> assertNotNull(r3),
                () -> assertEquals(2, reservationsC01.size()),
                () -> assertTrue(reservationsC01.stream()
                        .allMatch(r -> r.appartientA("C01"))),
                () -> assertEquals(1, reservationsC02.size()),
                () -> assertEquals(r3.getId(), reservationsC02.get(0).getId()),
                () -> assertEquals(3, reservationService.getReservations().size())
        );
    }
}
