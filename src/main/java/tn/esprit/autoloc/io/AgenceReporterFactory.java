package tn.esprit.autoloc.io;

public final class AgenceReporterFactory {

    private AgenceReporterFactory() {
    }

    public static IAgenceReporter createReport(Object caller) {
        AgenceStringReporter reporter = new AgenceStringReporter();
        if (caller != null && caller.getClass().isAnnotationPresent(HybridReport.class)) {
            return new AgenceHybridReporter();
        }
        return reporter;
    }
}
