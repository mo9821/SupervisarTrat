package medicalconsultation.exceptions;

/**
 * Un evento de entrada del caso de uso se ha invocado sin que se hayan completado con éxito
 * los pasos que lo preceden (incumplimiento de sus precondiciones).
 */
public class ProceduralException extends Exception {

    public ProceduralException(String message) {
        super(message);
    }
}
