package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import tn.esprit.autoloc.repository.dto.AgenceEmployeCount;
import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    String simuler(Long id, int jours, VehiculeOffre offre);
    Agence findByNomExact(String nom);
    List<Agence> findByAdressePartielle(String adresse);
    List<AgenceVehiculeCount> findAgencesWithVehicleCounts();
    Agence updateAvecNouveauxEmployes(Long id, Agence agence, List<Employe> employes);
    List<AgenceEmployeCount> findAgencesWithEmployeeCounts();
    List<String> controlerEffectifEtRapporterIncoherences();
}
