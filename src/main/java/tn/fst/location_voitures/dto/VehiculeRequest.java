package tn.fst.location_voitures.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import tn.fst.location_voitures.enums.StatutVehicule;

@Data
public class VehiculeRequest {

    @NotBlank(message = "L'immatriculation est obligatoire")
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;

    @NotNull(message = "L'année est obligatoire")
    @Min(value = 1950, message = "L'année doit être supérieure ou égale à 1950")
    private Integer annee;

    @NotNull(message = "Le kilométrage est obligatoire")
    @Min(value = 0, message = "Le kilométrage doit être positif")
    private Integer kilometrage;

    @NotNull(message = "L'identifiant de la catégorie est obligatoire")
    private Long categorieId;

    // facultatif : DISPONIBLE (par défaut) ou EN_MAINTENANCE ; LOUE est géré par les contrats
    private StatutVehicule statut;
}
