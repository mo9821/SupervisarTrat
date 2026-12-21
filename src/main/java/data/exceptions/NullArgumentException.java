package data.exceptions;

/**
 * Se lanza cuando una clase valor del paquete {@code data} recibe {@code null}
 * (objeto sin instanciar) en lugar del valor que debe encapsular.
 */
public class NullArgumentException extends Exception {

    public NullArgumentException(String message) {
        super(message);
    }
}
