package data; // Package for basic classes

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

import java.util.regex.Pattern;

/**
 * The personal identifying code in the National Health Service.
 * <p>
 * Código de Identificación Personal (CIP) grabado en la banda magnética de la tarjeta
 * sanitaria: una secuencia de 16 caracteres alfanuméricos. Clase valor inmutable.
 */
public final class HealthCardID {

    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9]{16}");

    private final String personalID;

    public HealthCardID(String code) throws NullArgumentException, IncorrectFormatException {
        if (code == null) {
            throw new NullArgumentException("HealthCardID: el CIP no puede ser null");
        }
        if (!FORMAT.matcher(code).matches()) {
            throw new IncorrectFormatException("HealthCardID: CIP mal formado '" + code
                    + "' (se esperan 16 caracteres alfanuméricos)");
        }
        this.personalID = code;
    }

    public String getPersonalID() {
        return personalID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthCardID hcardID = (HealthCardID) o;
        return personalID.equals(hcardID.personalID);
    }

    @Override
    public int hashCode() {
        return personalID.hashCode();
    }

    @Override
    public String toString() {
        return "HealthCardID{" + "personal code='" + personalID + '\'' + '}';
    }
}
