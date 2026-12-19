package ma.est.hotelservices.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

/**
 * Gère les réservations dans une liste locale et isolée.
 */
public class ReservationService {
    private final List<Reservation> reservations = new ArrayList<>();
    private final DisponibiliteService disponibiliteService;
    private final NotificationService notificationService;
    private int prochainNumero = 1;

    /**
     * Crée un service de réservation.
     *
     * @param disponibiliteService service de disponibilité non nul
     * @param notificationService service de notification non nul
     * @throws NullPointerException si un collaborateur est nul
     */
    public ReservationService(DisponibiliteService disponibiliteService,
                              NotificationService notificationService) {
        this.disponibiliteService = Objects.requireNonNull(disponibiliteService,
                "Le service de disponibilité est obligatoire.");
        this.notificationService = Objects.requireNonNull(notificationService,
                "Le service de notification est obligatoire.");
    }

    /**
     * Réserve une chambre pour un client si elle est disponible.
     *
     * @param chambre chambre à réserver
     * @param demande demande de séjour
     * @param idClient identifiant non vide du client
     * @return la réservation créée, ou null si la chambre n'est pas disponible
     * @throws IllegalArgumentException si l'identifiant client est vide
     */
    public Reservation reserver(Chambre chambre, Demande demande, String idClient) {
        if (idClient == null || idClient.isBlank()) {
            throw new IllegalArgumentException("Le client générique est obligatoire.");
        }
        if (!disponibiliteService.disponible(chambre, demande, reservations)) {
            return null;
        }

        String id = String.format("R%02d", prochainNumero);
        prochainNumero++;
        Reservation reservation = new Reservation(id, idClient, chambre.getNumero(),
                demande.getArrivee(), demande.getDepart());
        reservations.add(reservation);
        notificationService.simuler(idClient, "Réservation confirmée : " + id);
        return reservation;
    }

    /**
     * Consulte une réservation pour un acteur donné.
     *
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de l'acteur
     * @param reception vrai si l'acteur appartient à la réception
     * @return la réservation, ou null si elle est absente ou non autorisée
     */
    public Reservation consulter(String idReservation, String idActeur,
                                 boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return null;
        }
        if (!estAutorise(reservation, idActeur, reception)) {
            return null;
        }
        return reservation;
    }

    /**
     * Annule une réservation avec les droits de la réception.
     *
     * @param idReservation identifiant de la réservation
     * @return vrai si l'annulation a réussi
     */
    public boolean annuler(String idReservation) {
        return annuler(idReservation, null, true);
    }

    /**
     * Annule une réservation pour un acteur donné.
     *
     * @param idReservation identifiant de la réservation
     * @param idActeur identifiant de l'acteur
     * @param reception vrai si l'acteur appartient à la réception
     * @return vrai si l'annulation a réussi
     */
    public boolean annuler(String idReservation, String idActeur, boolean reception) {
        Reservation reservation = trouver(idReservation);
        if (reservation == null) {
            return false;
        }
        if (!estAutorise(reservation, idActeur, reception)) {
            return false;
        }
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return false;
        }

        reservations.replaceAll(actuelle ->
                actuelle == reservation ? reservation.annulee() : actuelle);
        notificationService.simuler(reservation.getIdClient(),
                "Réservation annulée : " + idReservation);
        return true;
    }

    /**
     * Liste les réservations d'un client.
     *
     * @param idClient identifiant du client
     * @return une liste non modifiable des réservations du client
     */
    public List<Reservation> consulterParClient(String idClient) {
        return reservations.stream()
                .filter(reservation -> reservation.appartientA(idClient))
                .toList();
    }

    /**
     * Retourne une vue non modifiable de toutes les réservations.
     *
     * @return une vue non modifiable de toutes les réservations
     */
    public List<Reservation> getReservations() {
        return Collections.unmodifiableList(reservations);
    }

    private boolean estAutorise(Reservation reservation, String idActeur,
                                boolean reception) {
        return reception || reservation.appartientA(idActeur);
    }

    private Reservation trouver(String idReservation) {
        if (reservations.isEmpty()) {
            return null;
        }
        for (Reservation reservation : reservations) {
            if (reservation.getId().equals(idReservation)) {
                return reservation;
            }
        }
        return null;
    }
}