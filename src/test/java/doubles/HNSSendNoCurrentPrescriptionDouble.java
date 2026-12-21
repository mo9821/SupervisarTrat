package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.exceptions.AnyCurrentPrescriptionException;

/** Doble del HNS: al registrar la documentación, ya no existe una prescripción vigente para la enfermedad. */
public class HNSSendNoCurrentPrescriptionDouble extends HNSSuccessDouble {

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc)
            throws AnyCurrentPrescriptionException {
        throw new AnyCurrentPrescriptionException("Sin prescripción vigente para " + illness);
    }
}
