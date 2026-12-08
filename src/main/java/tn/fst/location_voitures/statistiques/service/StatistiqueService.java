
package tn.fst.location_voitures.statistiques.service;

import org.springframework.stereotype.Service;
import tn.fst.location_voitures.statistiques.dto.ReservationMensuelleDTO;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.statistiques.repository.StatistiqueRepository;
import tn.fst.location_voitures.statistiques.dto.RevenuMensuelDTO;
import org.springframework.data.domain.PageRequest;
import tn.fst.location_voitures.statistiques.dto.VehiculePlusLoueDTO;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import tn.fst.location_voitures.exception.BusinessException;
import java.util.Arrays;
import tn.fst.location_voitures.enums.StatutReservation;
import tn.fst.location_voitures.enums.StatutContrat;
import tn.fst.location_voitures.statistiques.dto.TauxOccupationDTO;

@Service
public class StatistiqueService {

    private final StatistiqueRepository statistiqueRepository;

    public StatistiqueService(StatistiqueRepository statistiqueRepository) {
        this.statistiqueRepository = statistiqueRepository;
    }

    public List<RevenuMensuelDTO> obtenirRevenusMensuels() {

        List<Object[]> resultats = statistiqueRepository.obtenirRevenusMensuels();

        return resultats.stream()
                .map(ligne -> new RevenuMensuelDTO(
                        ((Number) ligne[0]).intValue(),
                        ((Number) ligne[1]).intValue(),
                        (BigDecimal) ligne[2]
                ))
                .toList();
    }

    public List<ReservationMensuelleDTO> obtenirReservationsMensuelles() {

        List<Object[]> resultats =
                statistiqueRepository.obtenirReservationsMensuelles(
                        StatutReservation.ANNULEE
                );

        return resultats.stream()
                .map(ligne -> new ReservationMensuelleDTO(
                        ((Number) ligne[0]).intValue(),
                        ((Number) ligne[1]).intValue(),
                        ((Number) ligne[2]).longValue()
                ))
                .toList();
    }

    public List<VehiculePlusLoueDTO> obtenirVehiculesLesPlusLoues() {

        List<Object[]> resultats =
                statistiqueRepository.obtenirVehiculesLesPlusLoues(
                        StatutReservation.ANNULEE,
                        PageRequest.of(0, 5)
                );

        return resultats.stream()
                .map(ligne -> new VehiculePlusLoueDTO(
                        ((Number) ligne[0]).longValue(),
                        (String) ligne[1],
                        (String) ligne[2],
                        ((Number) ligne[3]).longValue()
                ))
                .toList();
    }

    public TauxOccupationDTO obtenirTauxOccupation(
            LocalDate dateDebut, LocalDate dateFin) {

        if (dateDebut == null || dateFin == null ||
                dateFin.isBefore(dateDebut)) {
            // BusinessException : réponse 409 au lieu d'une erreur 500
            throw new BusinessException("Période invalide : la date de fin doit être après la date de début");
        }

        long nombreVehicules =
                statistiqueRepository.compterNombreVehicules();

        // ChronoUnit.DAYS donne le nombre total de jours (Period.getDays() ne donne que la partie "jours")
        long nombreJours = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;

        long capaciteTotale = nombreVehicules * nombreJours;

        List<Object[]> periodes =
                statistiqueRepository.obtenirPeriodesLocation(
                        dateDebut,
                        dateFin,
                        Arrays.asList(StatutContrat.EN_COURS, StatutContrat.TERMINE),
                        StatutReservation.ANNULEE
                );

        long joursLoues = 0;

        for (Object[] ligne : periodes) {

            LocalDate debutContrat = (LocalDate) ligne[1];
            LocalDate finContrat = (LocalDate) ligne[2];

            LocalDate debutEffectif =
                    debutContrat.isBefore(dateDebut) ? dateDebut : debutContrat;

            LocalDate finEffective =
                    finContrat.isAfter(dateFin) ? dateFin : finContrat;

            long jours = ChronoUnit.DAYS.between(debutEffectif, finEffective) + 1;

            joursLoues += jours;
        }

        BigDecimal taux = BigDecimal.ZERO;

        if (capaciteTotale > 0) {
            taux = BigDecimal.valueOf(joursLoues)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(capaciteTotale), 2,
                            RoundingMode.HALF_UP);
        }

        return new TauxOccupationDTO(
                dateDebut,
                dateFin,
                nombreVehicules,
                joursLoues,
                capaciteTotale,
                taux
        );
    }



}
