package medicalconsultation.exceptions;

/**
 * El informe de la última prueba diagnóstica no se puede presentar: está corrupto
 * (incompleto) o la HCE no contiene ningún informe válido.
 */
public class MedicalReportCorruptedException extends Exception {

    public MedicalReportCorruptedException(String message) {
        super(message);
    }
}
