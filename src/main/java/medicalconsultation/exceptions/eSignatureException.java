package medicalconsultation.exceptions;

/**
 * Se ha producido algún problema al estampar la firma electrónica del médico
 * (por ejemplo, el terminal no dispone de ella).
 * <p>
 * El nombre en minúscula se mantiene por fidelidad a la API del enunciado.
 */
public class eSignatureException extends Exception {

    public eSignatureException(String message) {
        super(message);
    }
}
