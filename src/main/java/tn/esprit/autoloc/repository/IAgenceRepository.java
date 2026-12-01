package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findAllByNom(String nom);

    List<Agence> findAllByAdresseContainingIgnoreCase(String adresse);

    @Query("select new tn.esprit.autoloc.repository.dto.AgenceVehiculeCount(a.idAgence, a.nom, count(v)) "
            + "from Agence a left join a.vehicules v group by a.idAgence, a.nom order by a.nom")
    List<AgenceVehiculeCount> findAgencesWithVehicleCounts();
}
