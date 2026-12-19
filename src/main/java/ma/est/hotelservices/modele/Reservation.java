package ma.est.hotelservices.modele;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Une réservation conservée uniquement en mémoire.
 */
public class Reservation {
    private final String id;
    private final String idClient;
    private final String numeroChambre;
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final StatutReservation statut;

    /**
     * Crée une réservation confirmée.
     *
     * @param id identifiant non nul de la réservation
     * @param idClient identifiant non nul du client
     * @param numeroChambre numéro non nul de la chambre
     * @param arrivee date d'arrivée non nulle
     * @param depart date de départ non nulle et postérieure à l'arrivée
     * @throws NullPointerException si une référence est nulle
     * @throws IllegalArgumentException si les dates sont incohérentes
     */
    public Reservation(String id, String idClient, String numeroChambre,
                       LocalDate arrivee, LocalDate depart) {
        this(id, idClient, numeroChambre, arrivee, depart,
                StatutReservation.CONFIRMEE);
    }

    private Reservation(String id, String idClient, String numeroChambre,
                        LocalDate arrivee, LocalDate depart,
                        StatutReservation statut) {
        this.id = Objects.requireNonNull(id, "L'identifiant est obligatoire.");
        this.idClient = Objects.requireNonNull(idClient,
                "L'identifiant client est obligatoire.");
        this.numeroChambre = Objects.requireNonNull(numeroChambre,
                "Le numéro de chambre est obligatoire.");
        this.arrivee = Objects.requireNonNull(arrivee,
                "La date d'arrivée est obligatoire.");
        this.depart = Objects.requireNonNull(depart,
                "La date de départ est obligatoire.");
        if (!arrivee.isBefore(depart)) {
            throw new IllegalArgumentException(
                    "La date d'arrivée doit précéder la date de départ.");
        }
        this.statut = Objects.requireNonNull(statut, "Le statut est obligatoire.");
    }

    /**
     * Retourne l'identifiant de la réservation.
     *
     * @return l'identifiant de la réservation
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne l'identifiant du client.
     *
     * @return l'identifiant du client
     */
    public String getIdClient() {
        return idClient;
    }

    /**
     * Retourne le numéro de la chambre réservée.
     *
     * @return le numéro de la chambre réservée
     */
    public String getNumeroChambre() {
        return numeroChambre;
    }

    /**
     * Retourne la date d'arrivée.
     *
     * @return la date d'arrivée
     */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /**
     * Retourne la date de départ.
     *
     * @return la date de départ
     */
    public LocalDate getDepart() {
        return depart;
    }

    /**
     * Retourne le statut courant de la réservation.
     *
     * @return le statut courant de la réservation
     */
    public StatutReservation getStatut() {
        return statut;
    }

    /**
     * Retourne une copie annulée de cette réservation, sans modifier l'original.
     * La mutation de l'état reste ainsi contrôlée par le service de réservation.
     *
     * @return une nouvelle réservation au statut annulé
     */
    public Reservation annulee() {
        return new Reservation(id, idClient, numeroChambre, arrivee, depart,
                StatutReservation.ANNULEE);
    }

    /**
     * Indique si la réservation appartient au client donné.
     *
     * @param idClient identifiant du client, éventuellement nul
     * @return vrai si l'identifiant correspond au propriétaire
     */
    public boolean appartientA(String idClient) {
        return this.idClient.equals(idClient);
    }

    /**
     * Détecte un chevauchement avec une demande sur l'intervalle
     * semi-ouvert [arrivée, départ[.
     *
     * @param demande demande à comparer
     * @return vrai si les deux séjours se chevauchent
     */
    public boolean chevauche(Demande demande) {
        return arrivee.isBefore(demande.getDepart())
                && demande.getArrivee().isBefore(depart);
    }

    /**
     * Indique si cette réservation entre en conflit avec une demande pour une
     * chambre donnée.
     *
     * @param chambre chambre concernée
     * @param demande demande à comparer
     * @return vrai si la réservation est active, porte sur la même chambre et
     *         chevauche la demande
     */
    public boolean estEnConflit(Chambre chambre, Demande demande) {
        if (statut == StatutReservation.ANNULEE) {
            return false;
        }
        if (!numeroChambre.equals(chambre.getNumero())) {
            return false;
        }
        return chevauche(demande);
    }
}