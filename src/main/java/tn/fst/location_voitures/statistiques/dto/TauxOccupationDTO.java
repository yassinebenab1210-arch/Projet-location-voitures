
package tn.fst.location_voitures.statistiques.dto;
import java.time.LocalDate;
import java.math.BigDecimal;

public class TauxOccupationDTO {

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private long nombreVehicules;
    private long joursLoues;
    private long capaciteTotale;
    private BigDecimal tauxOccupation;

    public TauxOccupationDTO(LocalDate dateDebut, LocalDate dateFin,
                             long nombreVehicules, long joursLoues,
                             long capaciteTotale, BigDecimal tauxOccupation) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.nombreVehicules = nombreVehicules;
        this.joursLoues = joursLoues;
        this.capaciteTotale = capaciteTotale;
        this.tauxOccupation = tauxOccupation;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public long getNombreVehicules() {
        return nombreVehicules;
    }

    public long getJoursLoues() {
        return joursLoues;
    }

    public long getCapaciteTotale() {
        return capaciteTotale;
    }

    public BigDecimal getTauxOccupation() {
        return tauxOccupation;
    }
}
