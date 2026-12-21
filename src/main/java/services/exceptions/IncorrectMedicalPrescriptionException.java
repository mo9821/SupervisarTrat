package services.exceptions;

/**
 * La prescripción médica contiene algún error (p. ej. un identificador de producto incorrecto)
 * o está incompleta, por lo que el HNS no puede registrarla.
 */
public class IncorrectMedicalPrescriptionException extends Exception {

    public IncorrectMedicalPrescriptionException(String message) {
        super(message);
    }
}
