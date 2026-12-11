package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ChambreTest {

    @Test
    @DisplayName("Une capacité nulle est refusée à la construction")
    void capaciteNulleDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Chambre("CH101", 0));
    }

    @Test
    @DisplayName("Une capacité négative est refusée à la construction")
    void capaciteNegativeDoitEtreRefusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new Chambre("CH101", -1));
    }

    @Test
    @DisplayName("Un numéro nul est refusé à la construction")
    void numeroNullDoitEtreRefuse() {
        assertThrows(NullPointerException.class,
                () -> new Chambre(null, 2));
    }

    @Test
    @DisplayName("Une chambre valide expose son numéro et sa capacité")
    void chambreValideDoitExposerSesCaracteristiques() {
        Chambre chambre = new Chambre("CH101", 3);

        assertEquals("CH101", chambre.getNumero());
        assertEquals(3, chambre.getCapacite());
    }
}
