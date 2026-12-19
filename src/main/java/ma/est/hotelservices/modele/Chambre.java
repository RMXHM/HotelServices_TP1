package ma.est.hotelservices.modele;

import java.util.Objects;

/**
 * Une chambre identifiée par son numéro et sa capacité.
 */
public class Chambre {
    private final String numero;
    private final int capacite;

    /**
     * Crée une chambre valide.
     *
     * @param numero numéro non nul de la chambre
     * @param capacite capacité strictement positive
     * @throws NullPointerException si le numéro est nul
     * @throws IllegalArgumentException si la capacité est nulle ou négative
     */
    public Chambre(String numero, int capacite) {
        this.numero = Objects.requireNonNull(numero,
                "Le numéro de chambre est obligatoire.");
        if (capacite <= 0) {
            throw new IllegalArgumentException(
                    "La capacité d'une chambre doit être strictement positive.");
        }
        this.capacite = capacite;
    }

    /**
     * Retourne le numéro de la chambre.
     *
     * @return le numéro de la chambre
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Retourne la capacité maximale de la chambre.
     *
     * @return la capacité maximale de la chambre
     */
    public int getCapacite() {
        return capacite;
    }
}