package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public ReservationResponse create(ReservationRequest request) {
        verifierDates(request);
        Client client = chargerClient(request.clientId());
        Vehicule vehicule = chargerVehicule(request.vehiculeId());
        Reservation reservation = reservationMapper.toEntity(request, client, vehicule);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    public ReservationResponse findById(Long id) {
        return reservationMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toResponse).toList();
    }

    @Override
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation existante = chargerOuEchouer(id);
        verifierDates(request);
        Client client = chargerClient(request.clientId());
        Vehicule vehicule = chargerVehicule(request.vehiculeId());
        reservationMapper.updateEntity(existante, request, client, vehicule);
        return reservationMapper.toResponse(reservationRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }

    private Reservation chargerOuEchouer(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Client chargerClient(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }

    private Vehicule chargerVehicule(Long vehiculeId) {
        return vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
    }

    private void verifierDates(ReservationRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin de la réservation ne peut pas être antérieure à la date de début");
        }
    }
    @Override
    public List<ReservationResponse> rechercher(Long idClient, Long idVehicule, LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin de la période ne peut pas être antérieure à la date de début");
        }
        chargerClient(idClient);        // 404 si inconnu
        chargerVehicule(idVehicule);    // 404 si inconnu
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, debut, fin)
                .stream().map(reservationMapper::toResponse).toList();
    }
}