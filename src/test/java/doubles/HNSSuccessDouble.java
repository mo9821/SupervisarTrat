package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import services.HealthNationalService;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;
import services.exceptions.IncorrectMedicalPrescriptionException;

import java.net.ConnectException;

/**
 * Doble del HNS para el escenario de éxito: el paciente está registrado, su HCE incluye un informe
 * completo de la última prueba diagnóstica, tiene una prescripción vigente para la enfermedad y el
 * HNS acepta el envío asignando un nuevo código de tratamiento.
 * <p>
 * También actúa como espía: registra los datos recibidos para comprobar la interacción.
 * Cada escenario de error es una subclase que sólo redefine el método que falla.
 */
public class HNSSuccessDouble implements HealthNationalService {

    private HealthCardID requestedCip;
    private String requestedIllness;
    private int sendCount;
    private HealthCardID sentCip;
    private MedicalHistory sentHistory;
    private String sentIllness;
    private MedicalPrescription sentPrescription;

    @Override
    public MedicalHistory getMedicalHistory(HealthCardID cip) throws ConnectException, HealthCardIDException {
        requestedCip = cip;
        return TestData.medicalHistory(cip);
    }

    @Override
    public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
            throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException {
        requestedIllness = illness;
        return TestData.currentPrescription(cip, illness);
    }

    @Override
    public MedicalPrescription sendHistoryAndPrescription(HealthCardID cip, MedicalHistory hce, String illness,
                                                          MedicalPrescription mPresc)
            throws IncorrectMedicalPrescriptionException, HealthCardIDException,
            AnyCurrentPrescriptionException, ConnectException {
        sendCount++;
        sentCip = cip;
        sentHistory = hce;
        sentIllness = illness;
        sentPrescription = mPresc;
        return generateTreatmCodeAndRegister(mPresc);
    }

    @Override
    public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc)
            throws IncorrectMedicalPrescriptionException, HealthCardIDException,
            AnyCurrentPrescriptionException, ConnectException {
        ePresc.setPrescCode(TestData.NEW_TREATMENT_CODE);
        return ePresc;
    }

    public HealthCardID getRequestedCip() {
        return requestedCip;
    }

    public String getRequestedIllness() {
        return requestedIllness;
    }

    public int getSendCount() {
        return sendCount;
    }

    public HealthCardID getSentCip() {
        return sentCip;
    }

    public MedicalHistory getSentHistory() {
        return sentHistory;
    }

    public String getSentIllness() {
        return sentIllness;
    }

    public MedicalPrescription getSentPrescription() {
        return sentPrescription;
    }
}
