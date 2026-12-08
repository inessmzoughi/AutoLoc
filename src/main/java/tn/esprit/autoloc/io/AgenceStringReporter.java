package tn.esprit.autoloc.io;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

import java.util.Locale;

public class AgenceStringReporter implements IAgenceReporter {
    @Override
    public String createReport(Agence agence, int nbJours, VehiculeOffre offre, double total) {
        return header(agence) + System.lineSeparator()
                + totalLine(nbJours, offre, total);
    }

    protected String header(Agence agence) {
        return "Agence : id=" + agence.getIdAgence()
                + ", nom=" + agence.getNom()
                + ", tél=" + agence.getTelephone();
    }

    protected String totalLine(int nbJours, VehiculeOffre offre, double total) {
        return "Total des tarifs (" + nbJours + " jours, offre " + offre + ") : "
                + String.format(Locale.US, "%.2f", total);
    }
}
