package tn.esprit.autoloc.io;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceReporter {
    String createReport(Agence agence, int nbJours, VehiculeOffre offre, double total);
}
