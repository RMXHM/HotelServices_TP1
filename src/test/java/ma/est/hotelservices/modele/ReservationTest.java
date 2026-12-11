package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReservationTest {

    @Test
    @DisplayName("Des dates incohérentes sont refusées à la construction")
    void datesIncoherentesDoiventEtreRefusees() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reservation("R01", "C01", "CH101",
                        LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 10)));
    }

    @Test
    @DisplayName("Un numéro de chambre nul est refusé à la construction")
    void numeroChambreNullDoitEtreRefuse() {
        assertThrows(NullPointerException.class,
                () -> new Reservation("R01", "C01", null,
                        LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12)));
    }

    @Test
    @DisplayName("annulee retourne une copie annulée sans modifier l'original")
    void annuleeDoitRetournerUneCopieSansModifierLOriginal() {
        Reservation originale = reservation(5, 10);

        Reservation annulee = originale.annulee();

        assertNotSame(originale, annulee);
        assertEquals(StatutReservation.CONFIRMEE, originale.getStatut());
        assertEquals(StatutReservation.ANNULEE, annulee.getStatut());
    }

    @Test
    @DisplayName("Le chevauchement respecte l'intervalle semi-ouvert")
    void chevauchementDoitRespecterLIntervalleSemiOuvert() {
        Reservation existante = reservation(5, 10);

        assertFalse(existante.chevauche(demande(2, 5)));
        assertTrue(existante.chevauche(demande(2, 6)));
        assertFalse(existante.chevauche(demande(10, 12)));
        assertTrue(existante.chevauche(demande(9, 12)));
    }

    @Test
    @DisplayName("appartientA compare l'identifiant du client")
    void appartientADoitComparerLIdentifiantClient() {
        Reservation reservation = reservation(5, 10);

        assertTrue(reservation.appartientA("C01"));
        assertFalse(reservation.appartientA("C02"));
        assertFalse(reservation.appartientA(null));
    }

    private Reservation reservation(int jourArrivee, int jourDepart) {
        return new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart));
    }

    private Demande demande(int jourArrivee, int jourDepart) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), 2);
    }
}
