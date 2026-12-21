package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.HealthNationalService;

import java.net.ConnectException;

/** Doble del HNS: la red o el servicio fallan en cualquier operación. */
public class HNSConnectionFailureDouble implements HealthNationalService {

    private static final String MESSAGE = "HNS no disponible";

    @Override
    public MedicalHistory getMedicalHistory(HealthCardID cip) throws ConnectException {
        throw new ConnectException(MESSAGE);
    }

    @Override
    public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness) throws ConnectException {
        throw new ConnectException(MESSAGE);
    }

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc) throws ConnectException {
        throw new ConnectException(MESSAGE);
    }

    @Override
    public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc) throws ConnectException {
        throw new ConnectException(MESSAGE);
    }
}
