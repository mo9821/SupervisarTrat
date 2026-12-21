package data.exceptions;

/**
 * Se lanza cuando el valor recibido por una clase valor del paquete {@code data}
 * no respeta el formato admitido (identificador mal formado, firma vacía, etc.).
 */
public class IncorrectFormatException extends Exception {

    public IncorrectFormatException(String message) {
        super(message);
    }
}
