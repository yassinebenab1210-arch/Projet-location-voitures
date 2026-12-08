package tn.fst.location_voitures.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.fst.location_voitures.dto.VehiculeRequest;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutVehicule;
import tn.fst.location_voitures.service.VehiculeService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final VehiculeService vehiculeService;

    // GET /api/vehicules?categorieId=1&marque=peugeot&statut=DISPONIBLE (critères facultatifs)
    @GetMapping
    public List<Vehicule> getAll(@RequestParam(required = false) Long categorieId,
                                 @RequestParam(required = false) String marque,
                                 @RequestParam(required = false) StatutVehicule statut) {
        if (categorieId == null && marque == null && statut == null) {
            return vehiculeService.findAll();
        }
        return vehiculeService.rechercher(categorieId, marque, statut);
    }

    @GetMapping("/{id}")
    public Vehicule getById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.create(request);
    }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehiculeService.delete(id);
    }
}
