package tn.esprit.autoloc.exception;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String attribute, Object value) {
        super("Ressource introuvable avec " + attribute + " = " + value);
    }

    public ResourceNotFoundException(Class<?> entityType, Object identifier) {
        super(entityType.getSimpleName() + " introuvable avec l'identifiant " + identifier);
    }
}
