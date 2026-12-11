package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Partie 3 - tests de systeme de bout en bout avec les vrais services.
 * Aucune doublure n'est utilisee.
 */
class HotelServicesSystemTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
    }

    @Test
    void parcoursCompletClientEtReception() {
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2),
                new Chambre("CH102", 4));
        Demande sejour = new Demande(LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15), 2);

        List<Chambre> dispoAvant = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        assertNotNull(r1);
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservationService.annuler(r1.getId());
        List<Chambre> dispoApres = recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2),
                new Chambre("CH102", 4));

        Demande demandeInvalide = new Demande(LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10), 2);
        List<Chambre> rechercheInvalide = recherche.rechercher(catalogue,
                demandeInvalide, reservationService.getReservations(), dispo);

        Demande demandeCorrigee = new Demande(LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14), 4);
        List<Chambre> rechercheCorrigee = recherche.rechercher(catalogue,
                demandeCorrigee, reservationService.getReservations(), dispo);

        Reservation reservationRefusee = reservationService.reserver(catalogue.get(0),
                demandeCorrigee, "C03");
        Reservation reservationAcceptee = reservationService.reserver(catalogue.get(1),
                demandeCorrigee, "C03");

        assertAll(
                () -> assertEquals(0, rechercheInvalide.size()),
                () -> assertEquals(1, rechercheCorrigee.size()),
                () -> assertEquals("CH102", rechercheCorrigee.get(0).getNumero()),
                () -> assertNull(reservationRefusee),
                () -> assertNotNull(reservationAcceptee),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), 2));
        }

        Demande sejour = new Demande(LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5), 2);
        for (int i = 0; i < 200; i++) {
            Reservation reservation = reservationService.reserver(catalogue.get(i),
                    sejour, "C" + i);
            assertNotNull(reservation);
        }

        // Echauffement de la JVM avant la mesure, puis recherche chronometree.
        assertEquals(300, recherche.rechercher(catalogue, sejour,
                reservationService.getReservations(), dispo).size());

        AtomicReference<List<Chambre>> resultat = new AtomicReference<>();
        assertTimeout(Duration.ofMillis(100), () -> resultat.set(
                recherche.rechercher(catalogue, sejour,
                        reservationService.getReservations(), dispo)));

        assertEquals(300, resultat.get().size());
    }
}
