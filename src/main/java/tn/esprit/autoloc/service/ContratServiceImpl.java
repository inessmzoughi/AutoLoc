package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;
import java.time.LocalDate;
import java.util.List;

@Service
public class ContratServiceImpl extends GenericServiceImpl<Contrat, Long> implements IContratService {

    private final IContratRepository contratRepository;

    public ContratServiceImpl(IContratRepository repository) {
        super(repository);
        this.contratRepository = repository;
    }

    @Override
    protected String getEntityName() {
        return "Contrat";
    }

    @Override
    protected Long getId(Contrat c) {
        return c.getIdContrat();
    }

    @Override
    protected void setFields(Contrat source, Contrat target) {
        target.setDateSignature(source.getDateSignature());
        target.setMontantTotal(source.getMontantTotal());
        target.setValide(source.isValide());
    }

    @Override
    public boolean check(Contrat c, boolean isNew) {
        return c != null
                && c.getDateSignature() != null
                && c.getMontantTotal() != null;
    }

    @Override
    public List<Contrat> findSignedThisYear() {
        LocalDate debut = LocalDate.now().withDayOfYear(1);
        LocalDate fin = debut.plusYears(1).minusDays(1);
        return contratRepository.findAllByDateSignatureBetween(debut, fin);
    }
}
