package tn.fst.location_voitures.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.location_voitures.entity.Client;
import tn.fst.location_voitures.exception.BusinessException;
import tn.fst.location_voitures.exception.ResourceNotFoundException;
import tn.fst.location_voitures.repository.ClientRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
    }

    public List<Client> rechercher(String nom, String cin) {
        return clientRepository.rechercher(vide(nom), vide(cin));
    }

    @Transactional
    public Client create(Client client) {
        if (clientRepository.existsByCin(client.getCin())) {
            throw new BusinessException("Un client avec ce CIN existe déjà");
        }
        if (clientRepository.existsByNumPermis(client.getNumPermis())) {
            throw new BusinessException("Un client avec ce numéro de permis existe déjà");
        }
        client.setId(null);
        return clientRepository.save(client);
    }

    @Transactional
    public Client update(Long id, Client data) {
        Client client = findById(id);
        if (clientRepository.existsByCinAndIdNot(data.getCin(), id)) {
            throw new BusinessException("Un client avec ce CIN existe déjà");
        }
        if (clientRepository.existsByNumPermisAndIdNot(data.getNumPermis(), id)) {
            throw new BusinessException("Un client avec ce numéro de permis existe déjà");
        }
        client.setNom(data.getNom());
        client.setPrenom(data.getPrenom());
        client.setCin(data.getCin());
        client.setEmail(data.getEmail());
        client.setTelephone(data.getTelephone());
        client.setNumPermis(data.getNumPermis());
        client.setDateExpirationPermis(data.getDateExpirationPermis());
        return clientRepository.save(client);
    }

    @Transactional
    public void delete(Long id) {
        Client client = findById(id);
        if (!client.getReservations().isEmpty()) {
            throw new BusinessException("Impossible de supprimer : ce client a des réservations");
        }
        clientRepository.delete(client);
    }

    // un paramètre vide (?nom=) compte comme absent
    private String vide(String valeur) {
        return (valeur == null || valeur.isBlank()) ? null : valeur.trim();
    }
}
