package services.exceptions;

/** El identificador del paciente (CIP) no está registrado en el HNS. */
public class HealthCardIDException extends Exception {

    public HealthCardIDException(String message) {
        super(message);
    }
}
