
package tn.fst.location_voitures.statistiques.controller;
import tn.fst.location_voitures.statistiques.dto.ReservationMensuelleDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.location_voitures.statistiques.dto.VehiculePlusLoueDTO;
import tn.fst.location_voitures.statistiques.service.StatistiqueService;
import tn.fst.location_voitures.statistiques.dto.RevenuMensuelDTO;
import java.time.LocalDate;
import tn.fst.location_voitures.statistiques.dto.TauxOccupationDTO;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    public StatistiqueController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping("/revenus-mensuels")
    public List<RevenuMensuelDTO> afficherRevenusMensuels() {
        return statistiqueService.obtenirRevenusMensuels();
    }

    @GetMapping("/reservations-mensuelles")
    public List<ReservationMensuelleDTO> afficherReservationsMensuelles() {
        return statistiqueService.obtenirReservationsMensuelles();
    }

    @GetMapping("/vehicules-plus-loues")
    public List<VehiculePlusLoueDTO> afficherVehiculesPlusLoues() {
        return statistiqueService.obtenirVehiculesLesPlusLoues();
    }

    @GetMapping("/taux-occupation")
    public TauxOccupationDTO afficherTauxOccupation(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return statistiqueService.obtenirTauxOccupation(dateDebut, dateFin);
    }



}
