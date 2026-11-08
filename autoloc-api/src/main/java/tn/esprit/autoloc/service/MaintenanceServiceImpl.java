package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;

@Service
@RequiredArgsConstructor
@Transactional
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final MaintenanceMapper maintenanceMapper;

    @Override
    public MaintenanceResponse create(MaintenanceRequest request) {
        verifierDates(request);
        Vehicule vehicule = chargerVehicule(request.vehiculeId());
        Maintenance maintenance = maintenanceMapper.toEntity(request, vehicule);
        return maintenanceMapper.toResponse(maintenanceRepository.save(maintenance));
    }

    @Override
    public MaintenanceResponse findById(Long id) {
        return maintenanceMapper.toResponse(chargerOuEchouer(id));
    }

    @Override
    public List<MaintenanceResponse> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toResponse).toList();
    }

    @Override
    public MaintenanceResponse update(Long id, MaintenanceRequest request) {
        Maintenance existante = chargerOuEchouer(id);
        verifierDates(request);
        Vehicule vehicule = chargerVehicule(request.vehiculeId());
        maintenanceMapper.updateEntity(existante, request, vehicule);
        return maintenanceMapper.toResponse(maintenanceRepository.save(existante));
    }

    @Override
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        maintenanceRepository.deleteById(id);
    }

    private Maintenance chargerOuEchouer(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }

    private Vehicule chargerVehicule(Long vehiculeId) {
        return vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
    }

    private void verifierDates(MaintenanceRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin de la maintenance ne peut pas être antérieure à la date de début");
        }
    }
}