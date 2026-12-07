package tn.fst.location_voitures.dto;

import tn.fst.location_voitures.enums.ModePaiement;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaiementRequest {

    @NotNull(message = "L'identifiant du contrat est obligatoire")
    private Long contratId;

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    @Digits(integer = 8, fraction = 2, message = "Le montant accepte au maximum 2 décimales")
    private BigDecimal montant;

    @NotNull(message = "Le mode de paiement est obligatoire")
    private ModePaiement mode;
}
