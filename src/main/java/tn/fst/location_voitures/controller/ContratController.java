package tn.fst.location_voitures.controller;

import tn.fst.location_voitures.dto.ContratRequest;
import tn.fst.location_voitures.dto.RetourRequest;
import tn.fst.location_voitures.dto.SituationPaiementResponse;
import tn.fst.location_voitures.entity.Contrat;
import tn.fst.location_voitures.entity.Paiement;
import tn.fst.location_voitures.enums.StatutContrat;
import tn.fst.location_voitures.service.ContratService;
import tn.fst.location_voitures.service.PaiementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final ContratService contratService;
    private final PaiementService paiementService;

    @GetMapping
    public List<Contrat> findAll(@RequestParam(required = false) StatutContrat statut,
                                 @RequestParam(required = false) Long clientId) {
        if (statut != null && clientId != null) {
            return contratService.findByStatutEtClient(statut, clientId);
        }
        if (statut != null) {
            return contratService.findByStatut(statut);
        }
        if (clientId != null) {
            return contratService.findByClient(clientId);
        }
        return contratService.findAll();
    }

    @GetMapping("/{id}")
    public Contrat findById(@PathVariable Long id) {
        return contratService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Contrat> creer(@Valid @RequestBody ContratRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contratService.creer(request));
    }

    @PutMapping("/{id}/retour")
    public Contrat cloturer(@PathVariable Long id, @Valid @RequestBody RetourRequest request) {
        return contratService.cloturer(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        contratService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/paiements")
    public List<Paiement> paiements(@PathVariable Long id) {
        return paiementService.findByContrat(id);
    }

    @GetMapping("/{id}/situation")
    public SituationPaiementResponse situation(@PathVariable Long id) {
        return paiementService.situation(id);
    }
}
