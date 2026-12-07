package tn.fst.location_voitures.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RetourRequest {

    @NotNull(message = "Le kilométrage au retour est obligatoire")
    @Min(value = 0, message = "Le kilométrage doit être positif")
    private Integer kilometrageRetour;
}
