package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;

@Component
public class MaintenanceMapper {

    public Maintenance toEntity(MaintenanceRequest request, Vehicule vehicule) {
        Maintenance maintenance = new Maintenance();
        updateEntity(maintenance, request, vehicule);
        return maintenance;
    }

    public void updateEntity(Maintenance maintenance, MaintenanceRequest request, Vehicule vehicule) {
        maintenance.setDateDebut(request.dateDebut());
        maintenance.setDateFin(request.dateFin());
        maintenance.setDescription(request.description());
        maintenance.setVehicule(vehicule);
    }

    public MaintenanceResponse toResponse(Maintenance maintenance) {
        Vehicule vehicule = maintenance.getVehicule();
        return new MaintenanceResponse(
                maintenance.getIdMaintenance(),
                maintenance.getDateDebut(),
                maintenance.getDateFin(),
                maintenance.getDescription(),
                vehicule == null ? null : vehicule.getIdVehicule(),
                vehicule == null ? null : vehicule.getImmatriculation());
    }
}