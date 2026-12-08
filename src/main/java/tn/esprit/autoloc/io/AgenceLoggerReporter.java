package tn.esprit.autoloc.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.repository.dto.AgenceEmployeCount;

@Component
public class AgenceLoggerReporter {

    public static final Logger LOGGER = LoggerFactory.getLogger(AgenceLoggerReporter.class);

    public void reportHeader(AgenceEmployeCount agence) {
        LOGGER.info("Agence id={}, nom={}, effectif déclaré={}, employés trouvés={}",
                agence.idAgence(), agence.nom(), agence.effectif(), agence.nbEmployes());
    }

    public void reportIncoherence(AgenceEmployeCount agence) {
        LOGGER.warn("Incohérence d'effectif pour l'agence {} (id={}): déclaré={}, réel={}",
                agence.nom(), agence.idAgence(), agence.effectif(), agence.nbEmployes());
    }
}
