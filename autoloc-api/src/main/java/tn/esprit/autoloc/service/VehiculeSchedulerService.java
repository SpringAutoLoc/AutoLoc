package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /**
     * Tous les jours à 1h00 (heure de Tunis) : pour chaque réservation confirmée
     * dont la date de fin est dépassée, la réservation passe à TERMINEE
     * et le véhicule redevient DISPONIBLE.
     */
    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now();

        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);

        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            // on ne touche pas à un véhicule en MAINTENANCE
            if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
            }
        }

        // pas de save() nécessaire : les entités sont gérées dans la transaction (dirty checking)
        log.info("[Scheduler] {} location(s) clôturée(s) (fin avant le {})", terminees.size(), aujourdhui);
    }
}