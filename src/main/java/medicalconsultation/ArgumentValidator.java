package medicalconsultation;

import medicalconsultation.exceptions.IncorrectParametersException;

/**
 * Validaciones de argumentos comunes a las clases del paquete {@code medicalconsultation},
 * todas asociadas a {@link IncorrectParametersException}.
 * <p>
 * Evita repetir en cada constructor y setter las mismas comprobaciones y mensajes
 * (smell <em>Duplicate Code</em>, refactoring <em>Extract Class</em>).
 */
final class ArgumentValidator {

    private ArgumentValidator() {
        // Clase de utilidad: no instanciable
    }

    /**
     * @return el propio valor si no es {@code null}
     * @throws IncorrectParametersException si el valor es {@code null}
     */
    static <T> T requireNonNull(T value, String item) throws IncorrectParametersException {
        if (value == null) {
            throw new IncorrectParametersException("Parámetro incorrecto: falta " + item);
        }
        return value;
    }

    /**
     * @return el propio texto si no es {@code null} ni está en blanco
     * @throws IncorrectParametersException si el texto es {@code null}, vacío o sólo contiene espacios
     */
    static String requireText(String value, String item) throws IncorrectParametersException {
        if (value == null || value.isBlank()) {
            throw new IncorrectParametersException("Parámetro incorrecto: " + item + " no puede estar vacío/a");
        }
        return value;
    }

    /**
     * @return el propio valor si es estrictamente positivo
     * @throws IncorrectParametersException si el valor es cero o negativo
     */
    static int requirePositive(int value, String item) throws IncorrectParametersException {
        if (value <= 0) {
            throw new IncorrectParametersException(
                    "Parámetro incorrecto: " + item + " debe ser positivo (valor recibido: " + value + ")");
        }
        return value;
    }
}
