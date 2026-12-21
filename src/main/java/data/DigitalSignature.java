package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

import java.util.Arrays;

/**
 * Firma electrónica del médico, representada como un {@code byte[]}.
 * <p>
 * Clase valor inmutable. Como los arrays son mutables, el constructor y el getter
 * trabajan con copias defensivas: ni quien crea la firma ni quien la consulta puede
 * alterar el contenido almacenado.
 */
public final class DigitalSignature {

    private final byte[] signature;

    public DigitalSignature(byte[] signature) throws NullArgumentException, IncorrectFormatException {
        this.signature = DataValidator.requireNonEmpty(signature, DigitalSignature.class).clone();
    }

    /** @return una copia de los bytes de la firma */
    public byte[] getSignature() {
        return signature.clone();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DigitalSignature that = (DigitalSignature) o;
        return Arrays.equals(signature, that.signature);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(signature);
    }

    /** No muestra el contenido de la firma, sólo su longitud. */
    @Override
    public String toString() {
        return "DigitalSignature{" + "length=" + signature.length + " bytes" + '}';
    }
}
