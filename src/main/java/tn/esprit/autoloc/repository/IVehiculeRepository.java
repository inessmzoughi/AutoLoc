package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Vehicule;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findAllByTarifJournalierGreaterThanEqual(BigDecimal tarif, Sort sort);

    @Query("select v from Vehicule v where v.immatriculation = :immatriculation")
    List<Vehicule> findByImmatriculation(@Param("immatriculation") String immatriculation);

    @Query("select v from Vehicule v where v.agence is not null "
            + "and (select count(e) from Employe e where e.agence = v.agence) >= :effectif")
    List<Vehicule> findVehiculesByAgencySizeAtLeast(@Param("effectif") long effectif);

    @Query("select distinct v.marque from Vehicule v order by v.marque")
    List<String> findDistinctMarques();

    @Query("select v from Vehicule v where v.tarifJournalier > "
            + "(select avg(v2.tarifJournalier) from Vehicule v2) order by v.tarifJournalier desc")
    List<Vehicule> findAboveAveragePrice();
}
