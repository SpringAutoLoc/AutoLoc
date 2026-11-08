package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementRequest;
import tn.esprit.autoloc.web.dto.PaiementResponse;

@Component
public class PaiementMapper {

    public Paiement toEntity(PaiementRequest request, Contrat contrat) {
        Paiement paiement = new Paiement();
        paiement.setMontant(request.montant());
        paiement.setDatePaiement(request.datePaiement());
        paiement.setModePaiement(request.modePaiement());
        paiement.setContrat(contrat);
        return paiement;
    }

    public PaiementResponse toResponse(Paiement paiement) {
        Contrat contrat = paiement.getContrat();
        return new PaiementResponse(
                paiement.getIdPaiement(),
                paiement.getMontant(),
                paiement.getDatePaiement(),
                paiement.getModePaiement(),
                contrat == null ? null : contrat.getIdContrat());
    }
}