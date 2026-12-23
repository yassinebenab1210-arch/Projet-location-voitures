package tn.fst.location_voitures.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.location_voitures.dto.VehiculeRequest;
import tn.fst.location_voitures.entity.Categorie;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.enums.StatutVehicule;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.VehiculeRepository;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final CategorieService categorieService;

    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    public Vehicule findById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id " + id));
    }

    public List<Vehicule> rechercher(Long categorieId, String marque, StatutVehicule statut) {
        String m = (marque == null || marque.isBlank()) ? null : marque.trim();
        return vehiculeRepository.rechercher(categorieId, m, statut);
    }

    @Transactional
    public Vehicule create(VehiculeRequest request) {
        if (vehiculeRepository.existsByImmatriculationIgnoreCase(request.getImmatriculation())) {
            throw new BusinessException("Un véhicule avec cette immatriculation existe déjà");
        }
        if (request.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("Le statut LOUE est attribué automatiquement à la création d'un contrat");
        }
        Vehicule vehicule = new Vehicule();
        remplir(vehicule, request);
        vehicule.setStatut(request.getStatut() != null ? request.getStatut() : StatutVehicule.DISPONIBLE);
        return vehiculeRepository.save(vehicule);
    }

    @Transactional
    public Vehicule update(Long id, VehiculeRequest request) {
        Vehicule vehicule = findById(id);
        if (vehiculeRepository.existsByImmatriculationIgnoreCaseAndIdNot(request.getImmatriculation(), id)) {
            throw new BusinessException("Un véhicule avec cette immatriculation existe déjà");
        }
        if (request.getKilometrage() < vehicule.getKilometrage()) {
            throw new BusinessException("Le kilométrage ne peut pas diminuer (actuel : "
                    + vehicule.getKilometrage() + ")");
        }
        if (request.getStatut() != null && request.getStatut() != vehicule.getStatut()) {
            if (request.getStatut() == StatutVehicule.LOUE || vehicule.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("Le statut LOUE est géré par les contrats (création et retour)");
            }
            if (request.getStatut() == StatutVehicule.EN_MAINTENANCE) {
                boolean reservationAVenir = vehicule.getReservations().stream().anyMatch(r ->
                        (r.getStatut() == StatutReservation.EN_ATTENTE || r.getStatut() == StatutReservation.CONFIRMEE)
                                && !r.getDateFin().isBefore(LocalDate.now()));
                if (reservationAVenir) {
                    throw new BusinessException("Ce véhicule a des réservations à venir : annulez-les ou modifiez-les avant la mise en maintenance");
                }
            }
            vehicule.setStatut(request.getStatut());
        }
        remplir(vehicule, request);
        return vehiculeRepository.save(vehicule);
    }

    @Transactional
    public void delete(Long id) {
        Vehicule vehicule = findById(id);
        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new BusinessException("Impossible de supprimer un véhicule actuellement loué");
        }
        if (!vehicule.getReservations().isEmpty()) {
            throw new BusinessException("Impossible de supprimer : ce véhicule a des réservations");
        }
        vehiculeRepository.delete(vehicule);
    }

    private void remplir(Vehicule vehicule, VehiculeRequest request) {
        Categorie categorie = categorieService.findById(request.getCategorieId());
        vehicule.setImmatriculation(request.getImmatriculation().trim());
        vehicule.setMarque(request.getMarque());
        vehicule.setModele(request.getModele());
        vehicule.setAnnee(request.getAnnee());
        vehicule.setKilometrage(request.getKilometrage());
        vehicule.setCategorie(categorie);
    }
}
