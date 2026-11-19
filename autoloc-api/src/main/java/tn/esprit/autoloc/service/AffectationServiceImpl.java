package tn.esprit.autoloc.service;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.web.dto.ContratResponse;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Transactional
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    private final ReservationMapper reservationMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    @Override
    public ReservationResponse affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));
        Client client = clientRepository.findFirstByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new IllegalArgumentException("Client introuvable : " + prenom + " " + nom));

        reservation.setClient(client);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public VehiculeResponse affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));
        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeResponse affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Véhicule introuvable avec l'immatriculation " + immatriculation));

        LocalDate today = LocalDate.now();
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(today);
        maintenance.setDateFin(today);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.getMaintenances().add(maintenance);
        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }
    private Contrat construireContrat(LocalDate dateSignature, BigDecimal montant,
                                      boolean valide, Reservation reservation) {
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montant != null ? montant : calculerMontant(reservation));
        contrat.setValide(valide);
        contrat.setReservation(reservation);   // Contrat owns the one-to-one
        reservation.setContrat(contrat);       // keep the inverse side consistent
        return contrat;
    }

    private BigDecimal calculerMontant(Reservation r) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin()));
        return r.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }

    @Override
    public ContratResponse affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        verifierDates(dateDebut, dateFin);
        Reservation reservation = reservationRepository
                .findFirstByDateDebutAndDateFinAndContratIsNull(dateDebut, dateFin)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucune réservation sans contrat trouvée pour la période " + dateDebut + " → " + dateFin));

        Contrat contrat = construireContrat(dateSignature, null, true, reservation);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }


    @Override
    public ReservationResponse creerReservationEtContratAssocie(ReservationWithContratRequestDTO dto) {
        verifierDates(dto.dateDebut(), dto.dateFin());
        Client client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", dto.clientId()));
        Vehicule vehicule = vehiculeRepository.findById(dto.vehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", dto.vehiculeId()));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation = reservationRepository.save(reservation);

        boolean valide = dto.valide() == null || dto.valide();
        contratRepository.save(construireContrat(dto.dateSignature(), dto.montantTotal(), valide, reservation));

        return reservationMapper.toResponse(reservation);
    }

    // methods go here (steps 5 to 9)
}