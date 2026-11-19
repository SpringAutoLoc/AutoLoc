package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

import java.time.LocalDate;

public interface IAffectationService {
    ReservationResponse affecterReservationAClient(Long idReservation, String nom, String prenom);
    VehiculeResponse affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);
    VehiculeResponse affecterMaintenanceAvehicule(String description, String immatriculation);
    ContratResponse affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
    ReservationResponse creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}