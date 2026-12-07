package tn.fst.location_voitures.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ContratRequest {

    @NotNull(message = "L'identifiant de la réservation est obligatoire")
    private Long reservationId;
}
