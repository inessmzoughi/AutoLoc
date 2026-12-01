package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String attribute, Object value) {
        super("Ressource introuvable avec " + attribute + " = " + value);
    }
}
