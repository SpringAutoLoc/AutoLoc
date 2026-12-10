package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findFirstByDateDebutAndDateFinAndContratIsNull(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    // KEYWORD 2 : réservations d'un client pour un véhicule, dateFin entre 2 dates, tri décroissant
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate debut, LocalDate fin);
}