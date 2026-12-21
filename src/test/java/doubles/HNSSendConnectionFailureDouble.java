package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;

import java.net.ConnectException;

/** Doble del HNS: la descarga inicial funciona, pero la conexión falla al enviar la HCE y la prescripción. */
public class HNSSendConnectionFailureDouble extends HNSSuccessDouble {

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc) throws ConnectException {
        throw new ConnectException("Conexión perdida con el HNS");
    }
}
