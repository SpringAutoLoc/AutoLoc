package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

import java.time.LocalDate;

@Tag(name = "Affectations")
@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final IAffectationService affectationService;

    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponse affecterReservationAClient(@PathVariable Long idReservation,
                                                          @RequestParam String nom,
                                                          @RequestParam String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse affecterVehiculeAEquipement(@PathVariable Long idVehicule,
                                                        @PathVariable Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @PutMapping("/maintenances")
    public VehiculeResponse affecterMaintenanceAvehicule(@RequestParam String description,
                                                         @RequestParam String immatriculation) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponse affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @PostMapping("/reservations-avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}