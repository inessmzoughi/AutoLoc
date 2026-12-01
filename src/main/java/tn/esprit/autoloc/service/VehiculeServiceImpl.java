package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.exception.NonUniqueResourceException;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;

    public VehiculeServiceImpl(IVehiculeRepository repository) {
        super(repository);
        this.vehiculeRepository = repository;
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
    public double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre) {
        double tarif = vehicule.getTarifJournalier().doubleValue();
        return switch (offre) {
            case STANDARD -> tarif * jours;
            case WEEKEND -> tarif * 0.80 * jours;
            case LONGUE_DUREE -> {
                double total = tarif * 0.75 * jours;
                yield total > 2000 ? total * 0.95 : total;
            }
        };
    }
}
