package medicalconsultation.exceptions;

/**
 * La fecha de finalización del tratamiento no es adecuada: falta, es la fecha actual o está
 * demasiado cercana, o bien está situada en el pasado.
 */
public class IncorrectEndingDateException extends Exception {

    public IncorrectEndingDateException(String message) {
        super(message);
    }
}
