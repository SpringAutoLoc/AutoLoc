package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Atelier 8 (scheduler)
    List<Contrat> findByValideTrueAndReservationDateFinBetween(LocalDate debut, LocalDate fin);

    // KEYWORD 1 : contrats d'un client (nom + prénom)
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    // JPQL 3 : contrats valides arrivant à échéance entre aujourd'hui et la limite
    @Query("""
            SELECT c FROM Contrat c
            WHERE c.valide = true
              AND c.reservation.dateFin BETWEEN :debut AND :limite
            ORDER BY c.reservation.dateFin ASC
            """)
    List<Contrat> findArrivantAEcheance(@Param("debut") LocalDate debut,
                                        @Param("limite") LocalDate limite);
}