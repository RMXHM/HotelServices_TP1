package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Une arrivée nulle rend la demande invalide")
    void arriveeNulleDoitRetournerFalse() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Un départ nul rend la demande invalide")
    void departNullDoitRetournerFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Une arrivée égale au départ est refusée")
    void arriveeEgaleDepartDoitRetournerFalse() {
        Demande demande = demande(10, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Une arrivée postérieure au départ est refusée")
    void arriveePosterieureADepartDoitRetournerFalse() {
        Demande demande = demande(12, 10, 2);

        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Une arrivée antérieure au départ est acceptée")
    void arriveeAnterieureADepartDoitRetournerTrue() {
        Demande demande = demande(8, 12, 2);

        assertTrue(demande.datesValides());
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
