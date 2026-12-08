
package tn.fst.location_voitures.statistiques.dto;

public class ReservationMensuelleDTO {

    private int annee;
    private int mois;
    private long nombreReservations;

    public ReservationMensuelleDTO(int annee, int mois, long nombreReservations) {
        this.annee = annee;
        this.mois = mois;
        this.nombreReservations = nombreReservations;
    }

    public int getAnnee() {
        return annee;
    }

    public int getMois() {
        return mois;
    }

    public long getNombreReservations() {
        return nombreReservations;
    }
}
