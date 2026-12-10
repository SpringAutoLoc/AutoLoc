package tn.esprit.autoloc.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.TopClientResponse;

public interface IClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findFirstByNomAndPrenom(String nom, String prenom);

    // JPQL 4 : clients classés par nombre de réservations (limité via Pageable → top 5)
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.TopClientResponse(
                       c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Reservation r
            JOIN r.client c
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC, c.nom ASC
            """)
    List<TopClientResponse> findTopClients(Pageable pageable);
}