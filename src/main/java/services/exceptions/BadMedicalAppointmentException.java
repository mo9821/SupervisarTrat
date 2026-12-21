package services.exceptions;

/**
 * Alguno de los datos de la cita es incorrecto, o bien la cita es incompatible
 * (por ejemplo, no está disponible o está situada en el pasado).
 */
public class BadMedicalAppointmentException extends Exception {

    public BadMedicalAppointmentException(String message) {
        super(message);
    }
}
