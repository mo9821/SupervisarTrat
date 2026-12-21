package medicalconsultation.exceptions;

/**
 * El formato de la pauta de administración o de la posología es incorrecto,
 * o bien la información está incompleta.
 */
public class IncorrectTakingGuidelinesException extends Exception {

    public IncorrectTakingGuidelinesException(String message) {
        super(message);
    }
}
