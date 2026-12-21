package medicalconsultation.exceptions;

/** El producto no forma parte de la prescripción médica. */
public class ProductNotInPrescriptionException extends Exception {

    public ProductNotInPrescriptionException(String message) {
        super(message);
    }
}
