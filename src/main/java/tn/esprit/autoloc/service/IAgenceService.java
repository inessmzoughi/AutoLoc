package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    String simuler(Long id, int jours, VehiculeOffre offre);
    Agence findByNomExact(String nom);
    List<Agence> findByAdressePartielle(String adresse);
    List<AgenceVehiculeCount> findAgencesWithVehicleCounts();
}
