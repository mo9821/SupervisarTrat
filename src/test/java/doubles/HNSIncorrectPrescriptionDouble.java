package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.exceptions.IncorrectMedicalPrescriptionException;

/** Doble del HNS: rechaza la prescripción enviada por contener algún error o estar incompleta. */
public class HNSIncorrectPrescriptionDouble extends HNSSuccessDouble {

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc)
            throws IncorrectMedicalPrescriptionException {
        throw new IncorrectMedicalPrescriptionException("Identificador de producto desconocido en la prescripción");
    }
}
