package ma.est.hotelservices.modele;

import java.time.LocalDate;

/** Les informations d'une demande de séjour. */
public class Demande {
    private final LocalDate arrivee;
    private final LocalDate depart;
    private final int nombrePersonnes;

    /**
     * Crée une demande de séjour. Les dates peuvent être nulles : elles sont
     * contrôlées par {@link #datesValides()}.
     *
     * @param arrivee date d'arrivée, éventuellement nulle
     * @param depart date de départ, éventuellement nulle
     * @param nombrePersonnes nombre de personnes demandé
     */
    public Demande(LocalDate arrivee, LocalDate depart, int nombrePersonnes) {
        this.arrivee = arrivee;
        this.depart = depart;
        this.nombrePersonnes = nombrePersonnes;
    }

    /** @return la date d'arrivée, éventuellement nulle */
    public LocalDate getArrivee() {
        return arrivee;
    }

    /** @return la date de départ, éventuellement nulle */
    public LocalDate getDepart() {
        return depart;
    }

    /** @return le nombre de personnes demandé */
    public int getNombrePersonnes() {
        return nombrePersonnes;
    }

    /** Une arrivée doit être strictement antérieure au départ. */
    public boolean datesValides() {
        return arrivee != null && depart != null && arrivee.isBefore(depart);
    }
}
