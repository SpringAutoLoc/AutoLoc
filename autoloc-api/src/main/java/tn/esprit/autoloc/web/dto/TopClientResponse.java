package tn.esprit.autoloc.web.dto;

public record TopClientResponse(
        Long idClient,
        String nom,
        String prenom,
        Long nbReservations
) {
}