package tn.fst.location_voitures.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.fst.location_voitures.dto.ReservationRequest;
import tn.fst.location_voitures.entity.Reservation;
import tn.fst.location_voitures.entity.Vehicule;
import tn.fst.location_voitures.service.ReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public List<Reservation> findAll() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public Reservation findById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation creer(@Valid @RequestBody ReservationRequest request) {
        return reservationService.creer(request);
    }

    @PutMapping("/{id}")
    public Reservation modifier(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return reservationService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        reservationService.supprimer(id);
    }

    @PutMapping("/{id}/confirmer")
    public Reservation confirmer(@PathVariable Long id) {
        return reservationService.confirmer(id);
    }

    @PutMapping("/{id}/annuler")
    public Reservation annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }

    @GetMapping("/client/{clientId}")
    public List<Reservation> parClient(@PathVariable Long clientId) {
        return reservationService.findByClient(clientId);
    }

    @GetMapping("/vehicule/{vehiculeId}")
    public List<Reservation> parVehicule(@PathVariable Long vehiculeId) {
        return reservationService.findByVehicule(vehiculeId);
    }

    @GetMapping("/disponibilites")
    public List<Vehicule> disponibilites(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reservationService.vehiculesDisponibles(debut, fin);
    }
}
