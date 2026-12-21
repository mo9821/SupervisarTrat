package services; // Package for involved services

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;
import services.exceptions.IncorrectMedicalPrescriptionException;

import java.net.ConnectException;

/**
 * External services for managing and storing ePrescriptions from population (HNS).
 * <p>
 * Nota: en el enunciado el segundo parámetro de {@code sendHistoryAndPrescription} aparece como
 * {@code History hce}; se ha corregido a {@link MedicalHistory}, que es la clase del dominio.
 */
public interface HealthNationalService {

    /** Recupera la HCE del paciente. */
    MedicalHistory getMedicalHistory(HealthCardID cip)
            throws ConnectException, HealthCardIDException;

    /** Recupera la prescripción médica del paciente para la enfermedad indicada. */
    MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
            throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException;

    /**
     * Transmite la HCE y la prescripción actualizadas. El HNS genera un código de tratamiento y
     * devuelve la prescripción registrada, que sustituye a la copia local.
     */
    MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                   MedicalPrescription mPresc)
            throws IncorrectMedicalPrescriptionException, HealthCardIDException,
            AnyCurrentPrescriptionException, ConnectException;

    // Internal operation
    MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc)
            throws IncorrectMedicalPrescriptionException, HealthCardIDException,
            AnyCurrentPrescriptionException, ConnectException;
}
