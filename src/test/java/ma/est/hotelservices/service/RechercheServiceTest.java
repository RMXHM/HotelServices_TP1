package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RechercheServiceTest {
    private RechercheService service;
    private DisponibiliteService disponibiliteService;

    @BeforeEach
    void preparer() {
        service = new RechercheService();
        disponibiliteService = new DisponibiliteService();
    }

    @Test
    @DisplayName("Seule la chambre sans conflit est retournée")
    void seuleLaChambreSansConflitDoitEtreRetournee() {
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Reservation reservation = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102),
                demande, List.of(reservation), disponibiliteService);

        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    @DisplayName("Un catalogue nul retourne une liste vide")
    void listeDeChambresAbsenteDoitRetournerUneListeVide() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(null, demande,
                List.of(), disponibiliteService);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("rechercher retourne une liste vide si disponibiliteService est null")
    void disponibiliteServiceNullDoitRetournerUneListeVide() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                List.of(), null);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Une liste de réservations nulle ne bloque pas la recherche")
    void reservationsNullesDoiventEtreIgnorees() {
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        List<Chambre> resultat = service.rechercher(List.of(ch101), demande,
                null, disponibiliteService);

        assertEquals(1, resultat.size());
        assertEquals("CH101", resultat.get(0).getNumero());
    }

    @Test
    @DisplayName("convertirCapacite convertit un entier valide")
    void convertirCapaciteValideDoitRetournerEntier() {
        assertEquals(4, service.convertirCapacite("4"));
    }

    @Test
    @DisplayName("convertirCapacite retourne 0 si la chaine est invalide")
    void convertirCapaciteInvalideDoitRetournerZero() {
        assertEquals(0, service.convertirCapacite("invalide"));
    }

    @Test
    @DisplayName("convertirCapacite retourne 0 si le texte est nul")
    void convertirCapaciteNulleDoitRetournerZero() {
        assertEquals(0, service.convertirCapacite(null));
    }
}
