package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("LONGUE_DUREE")
public class VehiculeStrategieOffreLongueDuree implements VehiculeStrategieOffre {
    @Override
    public double calcul(double tarifJournalier, int nbJours) {
        double total = tarifJournalier * 0.75 * nbJours;
        return total > 2_000 ? total * 0.95 : total;
    }
}
