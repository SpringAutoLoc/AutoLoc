package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequest request, Client client, Vehicule vehicule) {
        Reservation reservation = new Reservation();
        updateEntity(reservation, request, client, vehicule);
        return reservation;
    }

    public void updateEntity(Reservation reservation, ReservationRequest request,
                             Client client, Vehicule vehicule) {
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(request.statut());
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
    }

    public ReservationResponse toResponse(Reservation reservation) {
        Client client = reservation.getClient();
        Vehicule vehicule = reservation.getVehicule();
        return new ReservationResponse(
                reservation.getIdReservation(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getStatut(),
                client == null ? null : client.getIdClient(),
                client == null ? null : client.getPrenom() + " " + client.getNom(),
                vehicule == null ? null : vehicule.getIdVehicule(),
                vehicule == null ? null : vehicule.getImmatriculation());
    }
}