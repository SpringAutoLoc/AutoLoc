package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Tous les jours de la semaine (lundi au vendredi) à 7h00 (heure de Tunis) :
     * repère les contrats valides dont la réservation se termine dans les 48 prochaines heures.
     * Cron Spring : seconde minute heure jour-du-mois mois jour-de-semaine
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI", zone = "Africa/Tunis")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate limite = aujourdhui.plusDays(2); // 48 heures

        List<Contrat> contrats = contratRepository
                .findByValideTrueAndReservationDateFinBetween(aujourdhui, limite);

        if (contrats.isEmpty()) {
            log.info("[Scheduler] Aucun contrat n'arrive à échéance d'ici 48h ({} → {})", aujourdhui, limite);
            return;
        }

        log.info("[Scheduler] {} contrat(s) arrivent à échéance d'ici 48h ({} → {}) :",
                contrats.size(), aujourdhui, limite);
        contrats.forEach(c -> log.info("  - Contrat #{} | réservation #{} | fin de location le {}",
                c.getIdContrat(),
                c.getReservation().getIdReservation(),
                c.getReservation().getDateFin()));
    }
}