package medicalconsultation.exceptions;

/** El producto ya se encuentra en la prescripción médica. */
public class ProductAlreadyInPrescriptionException extends Exception {

    public ProductAlreadyInPrescriptionException(String message) {
        super(message);
    }
}
