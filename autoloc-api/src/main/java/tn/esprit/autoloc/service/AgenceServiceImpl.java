package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.dto.AgenceResponse;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceResponse;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    public AgenceResponse create(AgenceRequest request) {
        Agence agence = agenceMapper.toEntity(request);
        return agenceMapper.toResponse(agenceRepository.save(agence));
    }

    @Override
    public AgenceResponse findById(Long id) {
        return agenceMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<AgenceResponse> findAll() {
        return agenceRepository.findAll().stream()
                .map(agenceMapper::toResponse)
                .toList();
    }

    @Override
    public AgenceResponse update(Long id, AgenceRequest request) {
        Agence existante = chargerOuEchouer(id);
        agenceMapper.updateEntity(existante, request);
        return agenceMapper.toResponse(agenceRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }

    private Agence chargerOuEchouer(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
    @Override
    public List<AgenceResponse> findAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toResponse).toList();
    }

    @Override
    public List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence() {
        return agenceRepository.chiffreAffairesParAgence();
    }
}