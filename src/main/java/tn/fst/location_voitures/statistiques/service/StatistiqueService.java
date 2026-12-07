package tn.fst.location_voitures.statistiques.service;

import org.springframework.stereotype.Service;

@Service
public class StatistiqueService {

    public String obtenirStatistiques() {
        return "Les statistiques seront calculées ici.";
    }
}