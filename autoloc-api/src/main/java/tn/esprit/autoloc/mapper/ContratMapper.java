package tn.esprit.autoloc.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratResponse;

@Component
@RequiredArgsConstructor
public class ContratMapper {

    private final PaiementMapper paiementMapper;

    public Contrat toEntity(ContratRequest request, Reservation reservation) {
        Contrat contrat = new Contrat();
        updateEntity(contrat, request, reservation);
        if (request.paiements() != null) {
            request.paiements().forEach(p -> contrat.getPaiements().add(paiementMapper.toEntity(p, contrat)));
        }
        return contrat;
    }

    public void updateEntity(Contrat contrat, ContratRequest request, Reservation reservation) {
        contrat.setDateSignature(request.dateSignature());
        contrat.setMontantTotal(request.montantTotal());
        contrat.setValide(request.valide());
        contrat.setReservation(reservation);
    }

    public ContratResponse toResponse(Contrat contrat) {
        Reservation reservation = contrat.getReservation();
        return new ContratResponse(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.isValide(),
                reservation == null ? null : reservation.getIdReservation(),
                contrat.getPaiements().stream().map(paiementMapper::toResponse).toList());
    }
}