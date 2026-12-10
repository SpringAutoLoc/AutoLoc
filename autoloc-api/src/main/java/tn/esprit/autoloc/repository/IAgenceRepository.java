package tn.esprit.autoloc.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceResponse;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // KEYWORD 3 : agences ayant au moins un contrat dont le montant total > montant
    // chemin : Agence.vehicules -> Vehicule.reservations -> Reservation.contrat -> montantTotal
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    // JPQL 2 : chiffre d'affaires par agence
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceResponse(
                       a.idAgence, a.nom, SUM(c.montantTotal))
            FROM Contrat c
            JOIN c.reservation r
            JOIN r.vehicule v
            JOIN v.agence a
            GROUP BY a.idAgence, a.nom
            ORDER BY SUM(c.montantTotal) DESC
            """)
    List<ChiffreAffairesAgenceResponse> chiffreAffairesParAgence();
}