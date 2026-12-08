
package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.exception.NonUniqueResourceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCount;
import tn.esprit.autoloc.repository.dto.AgenceEmployeCount;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.HybridReport;

import java.util.List;

@Primary
@Service
@HybridReport
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long>
        implements IAgenceService {

    private final IVehiculeService vehiculeService;
    private final IAgenceRepository agenceRepository;
    private final IEmployeService employeService;
    private final AgenceLoggerReporter agenceLoggerReporter;

    // Constructeur avec injection des dépendances
    public AgenceServiceImpl(IAgenceRepository repository,
                             IVehiculeService vehiculeService,
                             IEmployeService employeService,
                             AgenceLoggerReporter agenceLoggerReporter) {
        super(repository);
        this.vehiculeService = vehiculeService;
        this.agenceRepository = repository;
        this.employeService = employeService;
        this.agenceLoggerReporter = agenceLoggerReporter;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
        if (source.getEffectif() != null) {
            target.setEffectif(source.getEffectif());
        }
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return agence != null
                && Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone())
                && (agence.getEffectif() == null || agence.getEffectif() >= 0);
    }

    @Override
    public Agence create(Agence agence) {
        if (agence != null && agence.getEffectif() == null) {
            agence.setEffectif(0);
        }
        return super.create(agence);
    }

    @Override
    public Agence findByNomExact(String nom) {
        List<Agence> resultats = agenceRepository.findAllByNom(nom);
        if (resultats.isEmpty()) {
            throw new ResourceNotFoundException("nom", nom);
        }
        if (resultats.size() > 1) {
            throw new NonUniqueResourceException("Plusieurs agences portent le nom : " + nom);
        }
        return resultats.get(0);
    }

    @Override
    public List<Agence> findByAdressePartielle(String adresse) {
        return agenceRepository.findAllByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    public List<AgenceVehiculeCount> findAgencesWithVehicleCounts() {
        return agenceRepository.findAgencesWithVehicleCounts();
    }

    @Override
    @Transactional
    public Agence updateAvecNouveauxEmployes(Long id, Agence agence, List<Employe> employes) {
        Agence updatedAgence = update(id, agence);
        if (employes == null || employes.isEmpty()) {
            return updatedAgence;
        }
        for (Employe employe : employes) {
            employe.setIdEmploye(null);
            updatedAgence.addEmploye(employe);
            employeService.create(employe);
        }
        updatedAgence.setEffectif(updatedAgence.getEmployes().size());
        return agenceRepository.save(updatedAgence);
    }

    @Override
    public List<AgenceEmployeCount> findAgencesWithEmployeeCounts() {
        return agenceRepository.findAgencesWithEmployeeCounts();
    }

    @Override
    public List<String> controlerEffectifEtRapporterIncoherences() {
        List<AgenceEmployeCount> agences = agenceRepository.findAgencesWithEmployeeCounts();
        List<String> incoherences = agences.stream()
                .filter(AgenceServiceImpl::effectifIncoherent)
                .map(agence -> "Agence " + agence.nom() + " (" + agence.idAgence()
                        + ") : effectif déclaré=" + agence.effectif()
                        + ", employés trouvés=" + agence.nbEmployes())
                .toList();
        agences.forEach(agenceLoggerReporter::reportHeader);
        agences.stream()
                .filter(AgenceServiceImpl::effectifIncoherent)
                .forEach(agenceLoggerReporter::reportIncoherence);
        return incoherences;
    }

    private static boolean effectifIncoherent(AgenceEmployeCount agence) {
        return agence.effectif() == null || agence.nbEmployes() == null
                || agence.effectif().longValue() != agence.nbEmployes().longValue();
    }

    @Override
    public boolean hasVehicules(Long id) {
        return !findById(id).getVehicules().isEmpty();
    }

    @Override
    public String simuler(Long id, int jours, VehiculeOffre offre) {

        Agence agence = findById(id);

        double total = 0;

        for (Vehicule v : agence.getVehicules()) {
            total += vehiculeService.calculTarif(v, jours, offre);
        }

        return AgenceReporterFactory.createReport(this).createReport(agence, jours, offre, total);
    }
}
