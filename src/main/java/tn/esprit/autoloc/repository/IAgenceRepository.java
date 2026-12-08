package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import tn.esprit.autoloc.repository.dto.AgenceEmployeCount;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
    List<Agence> findAllByNom(String nom);

    List<Agence> findAllByAdresseContainingIgnoreCase(String adresse);

    @Query("select new tn.esprit.autoloc.repository.dto.AgenceVehiculeCount(a.idAgence, a.nom, count(v)) "
            + "from Agence a left join a.vehicules v group by a.idAgence, a.nom order by a.nom")
    List<AgenceVehiculeCount> findAgencesWithVehicleCounts();

    @Query("select new tn.esprit.autoloc.repository.dto.AgenceEmployeCount(a.idAgence, a.nom, a.effectif, count(e)) "
            + "from Agence a left join a.employes e group by a.idAgence, a.nom, a.effectif order by a.nom")
    List<AgenceEmployeCount> findAgencesWithEmployeeCounts();
}
