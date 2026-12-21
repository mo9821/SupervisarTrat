package services.exceptions;

/** No existe ninguna prescripción médica activa del paciente para la enfermedad indicada. */
public class AnyCurrentPrescriptionException extends Exception {

    public AnyCurrentPrescriptionException(String message) {
        super(message);
    }
}
