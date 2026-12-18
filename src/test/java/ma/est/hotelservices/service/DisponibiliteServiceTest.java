package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DisponibiliteServiceTest {
    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    @Test
    @DisplayName("Une chambre nulle est refusée")
    void chambreNulleDoitEtreRefusee() {
        Demande demande = demande(8, 12, 2);

        assertFalse(service.disponible(null, demande, List.of()));
    }

    @Test
    @DisplayName("Une demande nulle est refusée")
    void demandeNulleDoitEtreRefusee() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    @DisplayName("Une liste de réservations vide laisse la chambre disponible")
    void listeVideDoitRendreLaChambreDisponible() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, List.of()));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 3})
    @DisplayName("Une capacité hors bornes est refusée")
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        Demande demande = demande(8, 12, nbPersonnes);

        assertFalse(service.disponible(chambre, demande, List.of()));
    }

    @Test
    @DisplayName("Les dates invalides ou nulles sont refusées")
    void datesInvalidesOuNullesDoiventEtreRefusees() {
        Demande demande1 =  demande(10, 10, 2);
        Demande demande2 = demande(12, 10, 2);
        Demande demandeOBJ = new Demande(LocalDate.of(2027, 6, 8), null, 2);
        assertAll(
                () -> assertFalse(service.disponible(chambre, demande1,List.of())),
                () -> assertFalse(service.disponible(chambre, demande2,List.of())),
                () -> assertFalse(service.disponible(chambre,
                        new Demande(null, LocalDate.of(2027, 6, 10), 2), List.of())),
                () -> assertFalse(service.disponible(chambre,demandeOBJ, List.of()))
        );
    }

    @ParameterizedTest
    @CsvSource({
        "2, 5, true",
        "10, 12, true",
        "8, 12, false",
        "4, 11, false"
    })
    @DisplayName("Les bornes de séjour respectent l'intervalle semi-ouvert")
    void bornesDeSejourFaceAUneReservationExistante(int jourArrivee,
                                                    int jourDepart,
                                                    boolean attendu) {
        Reservation reservation = reservation(5, 10);
        Demande demande = demande(jourArrivee, jourDepart, 2);

        boolean resultat = service.disponible(chambre, demande, List.of(reservation));

        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Une liste de réservations nulle ne provoque pas d'exception")
    void listeReservationsNulleDoitRendreLaChambreDisponibleSansException() {
        Demande demande = demande(8, 12, 2);

        assertTrue(service.disponible(chambre, demande, null));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }
}
