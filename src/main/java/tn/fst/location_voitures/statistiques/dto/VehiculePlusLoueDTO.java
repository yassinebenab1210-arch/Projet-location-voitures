
package tn.fst.location_voitures.statistiques.dto;

public class VehiculePlusLoueDTO {

    private Long vehiculeId;
    private String marque;
    private String modele;
    private long nombreLocations;

    public VehiculePlusLoueDTO(Long vehiculeId, String marque,
                               String modele, long nombreLocations) {
        this.vehiculeId = vehiculeId;
        this.marque = marque;
        this.modele = modele;
        this.nombreLocations = nombreLocations;
    }

    public Long getVehiculeId() {
        return vehiculeId;
    }

    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public long getNombreLocations() {
        return nombreLocations;
    }
}
