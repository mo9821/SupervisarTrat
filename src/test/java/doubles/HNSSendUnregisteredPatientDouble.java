package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.exceptions.HealthCardIDException;

/** Doble del HNS: al registrar la documentación, el CIP del paciente ya no consta como registrado. */
public class HNSSendUnregisteredPatientDouble extends HNSSuccessDouble {

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc) throws HealthCardIDException {
        throw new HealthCardIDException("Paciente no registrado en el HNS");
    }
}
