package tn.fst.location_voitures.service;

import tn.fst.location_voitures.enums.StatutContrat;
import tn.fst.location_voitures.dto.PaiementRequest;
import tn.fst.location_voitures.dto.SituationPaiementResponse;
import tn.fst.location_voitures.entity.Contrat;
import tn.fst.location_voitures.entity.Paiement;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.ContratRepository;
import tn.fst.location_voitures.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final ContratService contratService;
    private final ContratRepository contratRepository;

    public List<Paiement> findAll() {
        return paiementRepository.findAll();
    }

    public Paiement findById(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement introuvable avec l'id " + id));
    }

    public List<Paiement> findByContrat(Long contratId) {
        contratService.findById(contratId);
        return paiementRepository.findByContratId(contratId);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Paiement ajouter(PaiementRequest request) {
        // deux paiements simultanés du même contrat passent l'un après l'autre
        contratRepository.verrouiller(request.getContratId());
        Contrat contrat = contratService.findById(request.getContratId());

        BigDecimal dejaPaye = paiementRepository.sommePaiementsParContrat(contrat.getId());
        BigDecimal reste = contrat.getMontantTotal().subtract(dejaPaye);

        // règle : somme des paiements <= montant du contrat
        if (request.getMontant().compareTo(reste) > 0) {
            throw new BusinessException("Le paiement (" + request.getMontant()
                    + ") dépasse le reste à payer (" + reste + ")");
        }

        Paiement paiement = Paiement.builder()
                .contrat(contrat)
                .montant(request.getMontant())
                .mode(request.getMode())
                .datePaiement(LocalDate.now())
                .build();

        return paiementRepository.save(paiement);
    }

    @Transactional
    public void supprimer(Long id) {
        Paiement paiement = findById(id);
        if (paiement.getContrat().getStatut() == StatutContrat.TERMINE) {
            throw new BusinessException("Impossible de supprimer un paiement d'un contrat terminé");
        }
        paiement.getContrat().getPaiements().remove(paiement);
        paiementRepository.delete(paiement);
    }

    public SituationPaiementResponse situation(Long contratId) {
        Contrat contrat = contratService.findById(contratId);
        BigDecimal paye = paiementRepository.sommePaiementsParContrat(contratId);
        BigDecimal reste = contrat.getMontantTotal().subtract(paye);
        return new SituationPaiementResponse(contratId, contrat.getMontantTotal(), paye, reste,
                reste.compareTo(BigDecimal.ZERO) == 0);
    }
}
