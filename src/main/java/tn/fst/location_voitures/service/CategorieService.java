package tn.fst.location_voitures.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.location_voitures.entity.Categorie;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.CategorieRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategorieService {

    private final CategorieRepository categorieRepository;

    public List<Categorie> findAll() {
        return categorieRepository.findAll();
    }

    public Categorie findById(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catégorie introuvable : " + id));
    }

    @Transactional
    public Categorie create(Categorie categorie) {
        if (categorieRepository.existsByLibelleIgnoreCase(categorie.getLibelle())) {
            throw new BusinessException("Cette catégorie existe déjà");
        }
        categorie.setId(null);
        return categorieRepository.save(categorie);
    }

    @Transactional
    public Categorie update(Long id, Categorie data) {
        Categorie categorie = findById(id);
        if (categorieRepository.existsByLibelleIgnoreCaseAndIdNot(data.getLibelle(), id)) {
            throw new BusinessException("Cette catégorie existe déjà");
        }
        categorie.setLibelle(data.getLibelle());
        categorie.setDescription(data.getDescription());
        categorie.setPrixParJour(data.getPrixParJour());
        return categorieRepository.save(categorie);
    }

    @Transactional
    public void delete(Long id) {
        Categorie categorie = findById(id);
        if (!categorie.getVehicules().isEmpty()) {
            throw new BusinessException("Impossible de supprimer : des véhicules utilisent cette catégorie");
        }
        categorieRepository.delete(categorie);
    }
}