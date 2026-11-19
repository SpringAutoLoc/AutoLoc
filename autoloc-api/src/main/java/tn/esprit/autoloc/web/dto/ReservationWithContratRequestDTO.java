package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.StatutReservation;

public record ReservationWithContratRequestDTO(
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull StatutReservation statut,
        @NotNull Long clientId,
        @NotNull Long vehiculeId,
        @NotNull LocalDate dateSignature,
        @PositiveOrZero BigDecimal montantTotal,  // optional
        Boolean valide                            // optional, defaults to true
) {}