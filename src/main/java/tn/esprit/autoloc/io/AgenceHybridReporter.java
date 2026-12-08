package tn.esprit.autoloc.io;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

public class AgenceHybridReporter implements IAgenceReporter {

    private final AgenceStringReporter delegate;

    public AgenceHybridReporter() {
        this.delegate = new AgenceStringReporter();
    }

    @Override
    public String createReport(Agence agence, int nbJours, VehiculeOffre offre, double total) {
        AgenceLoggerReporter.LOGGER.info("{}", delegate.header(agence));
        return delegate.totalLine(nbJours, offre, total);
    }
}
