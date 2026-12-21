package medicalconsultation.exceptions;

/**
 * Indica algún tipo de error en los parámetros proporcionados como argumento
 * (valores nulos, textos vacíos, números fuera de rango, datos incoherentes...).
 */
public class IncorrectParametersException extends Exception {

    public IncorrectParametersException(String message) {
        super(message);
    }
}
