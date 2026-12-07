package tn.fst.location_voitures.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.location_voitures.entity.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}