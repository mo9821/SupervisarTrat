package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.HealthNationalService;
import services.exceptions.HealthCardIDException;

/** Doble del HNS: el CIP del paciente no está registrado. */
public class HNSUnregisteredPatientDouble implements HealthNationalService {

    private static final String MESSAGE = "Paciente no registrado en el HNS";

    @Override
    public MedicalHistory getMedicalHistory(HealthCardID cip) throws HealthCardIDException {
        throw new HealthCardIDException(MESSAGE);
    }

    @Override
    public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness) throws HealthCardIDException {
        throw new HealthCardIDException(MESSAGE);
    }

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc) throws HealthCardIDException {
        throw new HealthCardIDException(MESSAGE);
    }

    @Override
    public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc) throws HealthCardIDException {
        throw new HealthCardIDException(MESSAGE);
    }
}
