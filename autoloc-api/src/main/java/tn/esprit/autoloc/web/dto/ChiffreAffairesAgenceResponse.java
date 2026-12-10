package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

public record ChiffreAffairesAgenceResponse(
        Long idAgence,
        String nomAgence,
        BigDecimal chiffreAffaires
) {
}