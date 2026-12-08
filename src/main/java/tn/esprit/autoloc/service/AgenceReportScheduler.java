package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AgenceReportScheduler {

    private final IAgenceService agenceService;

    public AgenceReportScheduler(IAgenceService agenceService) {
        this.agenceService = agenceService;
    }

    @Scheduled(fixedRate = 15_000)
    public void reporterEffectifs() {
        agenceService.controlerEffectifEtRapporterIncoherences();
    }
}
