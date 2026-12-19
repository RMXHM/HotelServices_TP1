package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/**
 * Recherche les chambres qui satisfont une demande.
 */
public class RechercheService {
    private static final Logger LOGGER =
            Logger.getLogger(RechercheService.class.getName());

    /**
     * Recherche les chambres disponibles pour une demande. Les réservations
     * sont d'abord indexées par numéro de chambre afin d'éviter un parcours
     * complet du catalogue pour chaque chambre.
     *
     * @param chambres catalogue de chambres, éventuellement nul
     * @param demande demande recherchée, éventuellement nulle
     * @param reservations réservations existantes, éventuellement nulles
     * @param disponibiliteService service de disponibilité, éventuellement nul
     * @return la liste des chambres disponibles, jamais nulle
     */
    public List<Chambre> rechercher(List<Chambre> chambres, Demande demande,
                                    List<Reservation> reservations,
                                    DisponibiliteService disponibiliteService) {
        List<Chambre> resultat = new ArrayList<>();
        if (!parametresValides(chambres, demande, disponibiliteService)) {
            return resultat;
        }

        Map<String, List<Reservation>> reservationsParChambre =
                indexerReservations(reservations);
        for (Chambre chambre : chambres) {
            List<Reservation> reservationsChambre = reservationsParChambre
                    .getOrDefault(chambre.getNumero(), List.of());
            if (disponibiliteService.disponible(chambre, demande,
                    reservationsChambre)) {
                resultat.add(chambre);
            }
        }
        return resultat;
    }

    private boolean parametresValides(List<Chambre> chambres, Demande demande,
                                      DisponibiliteService disponibiliteService) {
        if (chambres == null || disponibiliteService == null) {
            return false;
        }
        return demande != null && demande.datesValides();
    }

    private Map<String, List<Reservation>> indexerReservations(
            List<Reservation> reservations) {
        Map<String, List<Reservation>> index = new HashMap<>();
        if (reservations == null) {
            return index;
        }
        for (Reservation reservation : reservations) {
            index.computeIfAbsent(reservation.getNumeroChambre(),
                    numero -> new ArrayList<>()).add(reservation);
        }
        return index;
    }

    /**
     * Convertit un texte en capacité numérique.
     *
     * @param texte texte à convertir
     * @return la capacité convertie, ou 0 si le texte est invalide
     */
    public int convertirCapacite(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Capacité invalide : " + texte, e);
            return 0;
        }
    }
}