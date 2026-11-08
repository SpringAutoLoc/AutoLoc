package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;

@Component
public class EmployeMapper {

    public Employe toEntity(EmployeRequest request, Agence agence) {
        Employe employe = new Employe();
        updateEntity(employe, request, agence);
        return employe;
    }

    public void updateEntity(Employe employe, EmployeRequest request, Agence agence) {
        employe.setNom(request.nom());
        employe.setPrenom(request.prenom());
        employe.setRole(request.role());
        employe.setAgence(agence);
    }

    public EmployeResponse toResponse(Employe employe) {
        Agence agence = employe.getAgence();
        return new EmployeResponse(
                employe.getIdEmploye(),
                employe.getNom(),
                employe.getPrenom(),
                employe.getRole(),
                agence == null ? null : agence.getIdAgence(),
                agence == null ? null : agence.getNom());
    }
}