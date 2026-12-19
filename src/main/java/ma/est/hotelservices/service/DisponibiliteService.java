package ma.est.hotelservices.service;

import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

/**
 * Vérifie si une chambre peut accepter une demande.
 */
public class DisponibiliteService {

    /**
     * Indique si une chambre peut accueillir la demande sur la période
     * demandée, sans conflit avec les réservations actives.
     *
     * @param chambre chambre à tester, éventuellement nulle
     * @param demande demande à tester, éventuellement nulle
     * @param reservations réservations existantes, éventuellement nulles
     * @return vrai si la chambre est disponible
     */
    public boolean disponible(Chambre chambre, Demande demande,
                              List<Reservation> reservations) {
        if (!demandeValide(chambre, demande)) {
            return false;
        }
        return aucuneReservationEnConflit(chambre, demande, reservations);
    }

    private boolean demandeValide(Chambre chambre, Demande demande) {
        if (chambre == null || demande == null) {
            return false;
        }
        if (!demande.datesValides()) {
            return false;
        }
        return demande.getNombrePersonnes() > 0
                && demande.getNombrePersonnes() <= chambre.getCapacite();
    }

    private boolean aucuneReservationEnConflit(Chambre chambre, Demande demande,
                                               List<Reservation> reservations) {
        if (reservations == null) {
            return true;
        }
        for (Reservation reservation : reservations) {
            if (reservation.estEnConflit(chambre, demande)) {
                return false;
            }
        }
        return true;
    }
}