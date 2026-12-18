package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Un collaborateur nul est refusé à la construction")
    void collaborateurNullDoitEtreRefuseALaConstruction() {
        assertThrows(NullPointerException.class,
                () -> new ReservationService(null, notificationService));
    }

    @Test
    @DisplayName("Une réservation disponible est confirmée et notifiée")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNotNull(reservation);
        assertAll(
                () -> assertEquals("R01", reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
        assertEquals("C01", notificationService.getNotifications().get(0).getDestinataire());
    }

    @Test
    @DisplayName("Une réservation en conflit n'est pas ajoutée")
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Un identifiant client vide est refusé")
    void identifiantClientVideDoitEtreRefuse() {
        Demande demandeCro1 = demande(5, 10, 2);
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demandeCro1, " "));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Un identifiant client nul est refusé")
    void identifiantClientNullDoitEtreRefuse() {
        Demande demandeCro = demande(5, 10, 2);
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demandeCro, null));
        assertEquals(0, service.getReservations().size());
    }

    @Test
    @DisplayName("Le propriétaire peut consulter sa réservation")
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Un autre client ne peut pas consulter la réservation d'un tiers")
    void autreClientNeDoitPasConsulterReservationDunTiers() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    @DisplayName("La réception peut consulter la réservation d'un client")
    void receptionDoitPouvoirConsulterReservationClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    @DisplayName("Une consultation avec un identifiant inexistant retourne null")
    void consultationIdentifiantInexistantDoitRetournerNull() {
        assertNull(service.consulter("R99", "REC01", true));

        service.reserver(chambre, demande(5, 10, 2), "C01");
        assertNull(service.consulter("R99", "REC01", true));
    }

    @Test
    @DisplayName("Le propriétaire peut annuler sa réservation")
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);
        Reservation annulee = service.consulter(reservation.getId(), "C01", false);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertNotNull(annulee),
                () -> assertEquals(StatutReservation.ANNULEE, annulee.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("La réception peut annuler la réservation d'un client")
    void receptionDoitPouvoirAnnulerReservationClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);
        Reservation annulee = service.consulter(reservation.getId(), "REC01", true);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertNotNull(annulee),
                () -> assertEquals(StatutReservation.ANNULEE, annulee.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Un client ne peut pas annuler la réservation d'un autre")
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("L'annulation d'une réservation laisse les autres intactes")
    void annulationNeModifiePasLesAutresReservations() {
        Reservation premiere = service.reserver(chambre, demande(5, 10, 2), "C01");
        Reservation seconde = service.reserver(chambre, demande(12, 15, 2), "C02");

        boolean annulee = service.annuler(premiere.getId(), "C01", false);

        assertAll(
                () -> assertTrue(annulee),
                () -> assertNotNull(seconde),
                () -> assertEquals(StatutReservation.ANNULEE,
                        service.consulter(premiere.getId(), "C01", false).getStatut()),
                () -> assertEquals(StatutReservation.CONFIRMEE,
                        service.consulter(seconde.getId(), "C02", false).getStatut())
        );
    }

    @Test
    @DisplayName("Une double annulation est refusée sans nouvelle notification")
    void doubleAnnulationDoitEtreRefuseeSansNouvelleNotification() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");
        service.annuler(reservation.getId(), "C01", false);

        boolean deuxiemeAnnulation = service.annuler(reservation.getId(), "C01", false);

        assertFalse(deuxiemeAnnulation);
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    @DisplayName("Une annulation avec un identifiant inexistant retourne false")
    void annulationIdentifiantInexistantDoitRetournerFalse() {
        assertFalse(service.annuler("R99", "REC01", true));
        assertEquals(0, notificationService.getNotifications().size());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
