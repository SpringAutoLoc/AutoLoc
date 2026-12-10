package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeResponse create(VehiculeRequest request) {
        Agence agence = chargerAgence(request.agenceId());
        List<Equipement> equipements = chargerEquipements(request.equipementIds());
        Vehicule vehicule = vehiculeMapper.toEntity(request, agence, equipements);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeResponse findById(Long id) {
        return vehiculeMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<VehiculeResponse> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toResponse).toList();
    }

    @Override
    public VehiculeResponse update(Long id, VehiculeRequest request) {
        Vehicule existant = chargerOuEchouer(id);
        Agence agence = chargerAgence(request.agenceId());
        List<Equipement> equipements = chargerEquipements(request.equipementIds());
        vehiculeMapper.updateEntity(existant, request, agence, equipements);
        return vehiculeMapper.toResponse(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    private Vehicule chargerOuEchouer(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Agence chargerAgence(Long agenceId) {
        return agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
    }

    private List<Equipement> chargerEquipements(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<Equipement> trouves = equipementRepository.findAllById(ids);
        for (Long id : ids) {
            boolean present = trouves.stream().anyMatch(e -> e.getIdEquipement().equals(id));
            if (!present) {
                throw new ResourceNotFoundException("Equipement", id);
            }
        }
        return new ArrayList<>(trouves);
    }
    @Override
    public List<VehiculeResponse> findDisponibles(String ville, CategorieVehicule categorie,
                                                  LocalDate debut, LocalDate fin) {
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        return vehiculeRepository.findDisponibles(ville, categorie, debut, fin)
                .stream().map(vehiculeMapper::toResponse).toList();
    }
}