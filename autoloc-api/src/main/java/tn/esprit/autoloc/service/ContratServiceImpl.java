package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;

    @Override
    public ContratResponse create(ContratRequest request) {
        Reservation reservation = chargerReservation(request.reservationId());
        Contrat contrat = contratMapper.toEntity(request, reservation);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    public ContratResponse findById(Long id) {
        return contratMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<ContratResponse> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toResponse).toList();
    }

    @Override
    public ContratResponse update(Long id, ContratRequest request) {
        Contrat existant = chargerOuEchouer(id);
        Reservation reservation = request.reservationId() == null
                ? existant.getReservation()
                : chargerReservation(request.reservationId());
        contratMapper.updateEntity(existant, request, reservation);
        return contratMapper.toResponse(contratRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    private Contrat chargerOuEchouer(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Reservation chargerReservation(Long reservationId) {
        if (reservationId == null) {
            return null;
        }
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
    }
    @Override
    public List<ContratResponse> findByClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream().map(contratMapper::toResponse).toList();
    }

    @Override
    public List<ContratResponse> findArrivantAEcheance(int heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être strictement positif");
        }
        LocalDateTime maintenant = LocalDateTime.now(ZoneId.of("Africa/Tunis"));
        LocalDate debut = maintenant.toLocalDate();
        LocalDate limite = maintenant.plusHours(heures).toLocalDate();
        return contratRepository.findArrivantAEcheance(debut, limite)
                .stream().map(contratMapper::toResponse).toList();
    }
}