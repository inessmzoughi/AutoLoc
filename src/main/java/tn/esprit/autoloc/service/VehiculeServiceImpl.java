package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.exception.NonUniqueResourceException;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.calcul.VehiculeStrategieOffre;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.Map;
@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final Map<String, VehiculeStrategieOffre> strategiesOffre;

    public VehiculeServiceImpl(IVehiculeRepository repository,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository,
                               Map<String, VehiculeStrategieOffre> strategiesOffre) {
        super(repository);
        this.vehiculeRepository = repository;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
        this.strategiesOffre = strategiesOffre;
    }

    @Override
    protected String getEntityName() {
        return "Véhicule";
    }

    @Override
    protected Long getId(Vehicule v) {
        return v.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule v, boolean isNew) {
        return v != null
                && Utils.isNotEmpty(v.getImmatriculation())
                && Utils.isNotEmpty(v.getMarque())
                && Utils.isNotEmpty(v.getModele())
                && v.getCategorie() != null
                && v.getTarifJournalier() != null
                && v.getStatut() != null;
    }

    @Override
    public List<Vehicule> findByTarifMinimum(BigDecimal tarif) {
        return vehiculeRepository.findAllByTarifJournalierGreaterThanEqual(
                tarif, Sort.by(Sort.Direction.DESC, "tarifJournalier"));
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        List<Vehicule> resultats = vehiculeRepository.findByImmatriculation(immatriculation);
        if (resultats.isEmpty()) {
            throw new ResourceNotFoundException("immatriculation", immatriculation);
        }
        if (resultats.size() > 1) {
            throw new NonUniqueResourceException(
                    "Plusieurs véhicules ont l'immatriculation : " + immatriculation);
        }
        return resultats.get(0);
    }

    @Override
    public List<Vehicule> findByAgencySizeAtLeast(long effectif) {
        if (effectif < 0) {
            throw new IllegalArgumentException("L'effectif doit être positif ou nul.");
        }
        return vehiculeRepository.findVehiculesByAgencySizeAtLeast(effectif);
    }

    @Override
    public List<String> findDistinctMarques() {
        return vehiculeRepository.findDistinctMarques();
    }

    @Override
    public List<Vehicule> findAboveAveragePrice() {
        return vehiculeRepository.findAboveAveragePrice();
    }

    @Override
    public Vehicule createDefault() {
        Vehicule vehicule = new Vehicule();
        String jour = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        vehicule.setImmatriculation("AUTO-" + jour + "-" + UUID.randomUUID().toString().substring(0, 8));
        vehicule.setMarque("Autoloc");
        vehicule.setModele("Standard");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(BigDecimal.ZERO);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return create(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterAgence(Long id) {
        Vehicule vehicule = findById(id);
        vehicule.setAgence(null);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule affecterAgence(Long id, Long idAgence) {
        Vehicule vehicule = findById(id);
        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException(Agence.class, idAgence));
        vehicule.setAgence(agence);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long id, Long idEquipement) {
        Vehicule vehicule = findById(id);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException(Equipement.class, idEquipement));
        vehicule.addEquipement(equipement);
        return vehiculeRepository.save(vehicule);
    }
    @Override
    public double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre) {
        if (vehicule == null || vehicule.getTarifJournalier() == null || offre == null || jours < 0) {
            throw new IllegalArgumentException("Le véhicule, l'offre et un nombre de jours positif sont requis.");
        }
        VehiculeStrategieOffre strategie = strategiesOffre.get(offre.name());
        if (strategie == null) {
            throw new IllegalArgumentException("Aucune stratégie définie pour l'offre " + offre);
        }
        return strategie.calcul(vehicule.getTarifJournalier().doubleValue(), jours);
    }
}
