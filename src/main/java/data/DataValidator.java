package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

import java.util.regex.Pattern;

/**
 * Validaciones comunes de las clases valor del paquete {@code data}.
 * <p>
 * Surge del refactoring <em>Extract Class</em> aplicado al código duplicado de los
 * constructores de {@link HealthCardID}, {@link ProductID} y {@link ePrescripCode}.
 * Centraliza también el formato de los mensajes de las excepciones.
 */
final class DataValidator {

    private DataValidator() {
        // Clase de utilidad: no instanciable
    }

    /**
     * Comprueba que el valor no es {@code null}.
     *
     * @param value valor recibido por el constructor de la clase valor
     * @param owner clase valor que realiza la comprobación (para el mensaje)
     * @return el propio valor, para poder encadenar la asignación
     * @throws NullArgumentException si {@code value} es {@code null}
     */
    static <T> T requireNonNull(T value, Class<?> owner) throws NullArgumentException {
        if (value == null) {
            throw new NullArgumentException(owner.getSimpleName() + ": el valor no puede ser null");
        }
        return value;
    }

    /**
     * Comprueba que un código no es {@code null} y que respeta el formato indicado.
     *
     * @param code           código recibido
     * @param format         expresión regular que debe cumplir el código completo
     * @param owner          clase valor que realiza la comprobación (para el mensaje)
     * @param expectedFormat descripción legible del formato admitido
     * @return el propio código, ya validado
     * @throws NullArgumentException     si el código es {@code null}
     * @throws IncorrectFormatException si el código no cumple el formato
     */
    static String requireCode(String code, Pattern format, Class<?> owner, String expectedFormat)
            throws NullArgumentException, IncorrectFormatException {
        requireNonNull(code, owner);
        if (!format.matcher(code).matches()) {
            throw new IncorrectFormatException(owner.getSimpleName() + ": código mal formado '" + code
                    + "' (se esperan " + expectedFormat + ")");
        }
        return code;
    }
}
