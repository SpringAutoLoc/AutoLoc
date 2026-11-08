package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EquipementMapper;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.web.dto.EquipementRequest;
import tn.esprit.autoloc.web.dto.EquipementResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;
    private final EquipementMapper equipementMapper;

    @Override
    public EquipementResponse create(EquipementRequest request) {
        Equipement equipement = equipementMapper.toEntity(request);
        return equipementMapper.toResponse(equipementRepository.save(equipement));
    }

    @Override
    public EquipementResponse findById(Long id) {
        return equipementMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<EquipementResponse> findAll() {
        return equipementRepository.findAll().stream().map(equipementMapper::toResponse).toList();
    }

    @Override
    public EquipementResponse update(Long id, EquipementRequest request) {
        Equipement existant = chargerOuEchouer(id);
        equipementMapper.updateEntity(existant, request);
        return equipementMapper.toResponse(equipementRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!equipementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Equipement", id);
        }
        equipementRepository.deleteById(id);
    }

    private Equipement chargerOuEchouer(Long id) {
        return equipementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }
}