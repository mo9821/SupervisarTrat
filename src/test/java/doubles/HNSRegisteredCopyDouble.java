package doubles;

import medicalconsultation.MedicalPrescription;

/**
 * Doble del HNS que, como haría el servicio real, devuelve la prescripción registrada como un
 * objeto distinto del enviado. Permite comprobar que el terminal sustituye su copia local.
 */
public class HNSRegisteredCopyDouble extends HNSSuccessDouble {

    private MedicalPrescription registeredPrescription;

    @Override
    public MedicalPrescription generateTreatmCodeAndRegister(MedicalPrescription ePresc) {
        registeredPrescription = TestData.currentPrescription(ePresc.getCip(), ePresc.getIllness());
        registeredPrescription.setPrescCode(TestData.NEW_TREATMENT_CODE);
        return registeredPrescription;
    }

    public MedicalPrescription getRegisteredPrescription() {
        return registeredPrescription;
    }
}
