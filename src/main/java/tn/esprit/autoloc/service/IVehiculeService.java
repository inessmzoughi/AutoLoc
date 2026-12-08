package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;
import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre);
    List<Vehicule> findByTarifMinimum(BigDecimal tarif);
    Vehicule findByImmatriculation(String immatriculation);
    List<Vehicule> findByAgencySizeAtLeast(long effectif);
    List<String> findDistinctMarques();
    List<Vehicule> findAboveAveragePrice();
    Vehicule createDefault();
    Vehicule desaffecterAgence(Long id);
    Vehicule affecterAgence(Long id, Long idAgence);
    Vehicule affecterEquipement(Long id, Long idEquipement);
}
