package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

import java.util.regex.Pattern;

/**
 * Código de la prescripción médica (código de tratamiento asignado por el HNS).
 * <p>
 * Formato escogido: 2 letras mayúsculas (comunidad emisora, p. ej. {@code CT}) seguidas de
 * 10 dígitos, por ejemplo {@code CT0000012345}. Clase valor inmutable.
 * <p>
 * El nombre en minúscula se mantiene por fidelidad a la API del enunciado.
 */
public final class ePrescripCode {

    private static final Pattern FORMAT = Pattern.compile("[A-Z]{2}[0-9]{10}");

    private final String code;

    public ePrescripCode(String code) throws NullArgumentException, IncorrectFormatException {
        if (code == null) {
            throw new NullArgumentException("ePrescripCode: el código de prescripción no puede ser null");
        }
        if (!FORMAT.matcher(code).matches()) {
            throw new IncorrectFormatException("ePrescripCode: código de prescripción mal formado '" + code
                    + "' (se esperan 2 letras mayúsculas y 10 dígitos)");
        }
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ePrescripCode that = (ePrescripCode) o;
        return code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "ePrescripCode{" + "code='" + code + '\'' + '}';
    }
}
