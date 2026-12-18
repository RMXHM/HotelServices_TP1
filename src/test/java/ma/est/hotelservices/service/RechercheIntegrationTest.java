package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
 * Partie 3 - integration reelle de RechercheService avec ReservationService,
 * DisponibiliteService et NotificationService. Aucun mock n'est utilise.
 */
class RechercheIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private RechercheService recherche;
    private ReservationService reservationService;
    private List<Chambre> catalogue;

    @BeforeEach
    void preparer() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        recherche = new RechercheService();
        reservationService = new ReservationService(dispo, notif);
        catalogue = List.of(new Chambre("CH101", 2), new Chambre("CH102", 4),
                new Chambre("CH103", 2));
    }

    @Test
    @DisplayName("La recherche exclut une chambre réservée et filtre par capacité")
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        Reservation reservation = reservationService.reserver(catalogue.get(0),
                new Demande(LocalDate.of(2027, 8, 1),
                        LocalDate.of(2027, 8, 5), 2), "C01");

        Demande demandeDeuxPersonnes = new Demande(LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 2);
        Demande demandeTroisPersonnes = new Demande(LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 3);

        List<Chambre> resultatDeuxPersonnes = recherche.rechercher(catalogue,
                demandeDeuxPersonnes, reservationService.getReservations(), dispo);
        List<Chambre> resultatTroisPersonnes = recherche.rechercher(catalogue,
                demandeTroisPersonnes, reservationService.getReservations(), dispo);

        assertAll(
                () ->assertNotNull(reservation),
                () -> assertEquals(2, resultatDeuxPersonnes.size()),
                () -> assertEquals(List.of("CH102", "CH103"), resultatDeuxPersonnes.stream()
                        .map(Chambre::getNumero).toList()),
                () -> assertEquals(1, resultatTroisPersonnes.size()),
                () -> assertEquals("CH102", resultatTroisPersonnes.get(0).getNumero())
        );
    }

    @Test
    @DisplayName("L'annulation réintègre la chambre dans la recherche")
    void annulationReintegreLaChambreDansLaRecherche() {
        Reservation reservation = reservationService.reserver(catalogue.get(0),
                new Demande(LocalDate.of(2027, 8, 1),
                        LocalDate.of(2027, 8, 5), 2), "C01");
        assertNotNull(reservation);

        Demande demande = new Demande(LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 2);
        List<Chambre> avantAnnulation = recherche.rechercher(catalogue, demande,
                reservationService.getReservations(), dispo);
        boolean annulee = reservationService.annuler(reservation.getId());
        List<Chambre> apresAnnulation = recherche.rechercher(catalogue, demande,
                reservationService.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, avantAnnulation.size()),
                () -> assertTrue(annulee),
                () -> assertEquals(3, apresAnnulation.size()),
                () -> assertEquals(List.of("CH101", "CH102", "CH103"),
                        apresAnnulation.stream().map(Chambre::getNumero).toList())
        );
    }
}
