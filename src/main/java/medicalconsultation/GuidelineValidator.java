package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;

/**
 * Validaciones de los datos de una pauta de administración y de su posología.
 * <p>
 * Agrupa en un único punto (Extract Class) las comprobaciones que comparten
 * {@link Posology} y {@link TakingGuideline}, todas ellas asociadas a
 * {@link IncorrectTakingGuidelinesException}.
 */
final class GuidelineValidator {

    private GuidelineValidator() {
        // Clase de utilidad: no instanciable
    }

    /**
     * @param value valor numérico de la pauta (dosis, frecuencia o duración)
     * @param item  descripción del dato, para el mensaje de error
     * @return el propio valor si es un número finito estrictamente positivo
     * @throws IncorrectTakingGuidelinesException si es cero, negativo, NaN o infinito
     */
    static float requirePositive(float value, String item) throws IncorrectTakingGuidelinesException {
        if (!Float.isFinite(value) || value <= 0) {
            throw new IncorrectTakingGuidelinesException(
                    item + " debe ser un número positivo (valor recibido: " + value + ")");
        }
        return value;
    }

    /**
     * @param value dato obligatorio de la pauta
     * @param item  descripción del dato, para el mensaje de error
     * @return el propio valor si no es {@code null}
     * @throws IncorrectTakingGuidelinesException si falta el dato (pauta incompleta)
     */
    static <T> T requirePresent(T value, String item) throws IncorrectTakingGuidelinesException {
        if (value == null) {
            throw new IncorrectTakingGuidelinesException("Pauta incompleta: falta " + item);
        }
        return value;
    }
}
