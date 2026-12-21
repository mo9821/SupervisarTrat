package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;

/** Doble del HNS: la HCE del paciente no contiene ningún informe de pruebas diagnósticas. */
public class HNSWithoutDiagnosticReportDouble extends HNSSuccessDouble {

    @Override
    public MedicalHistory getMedicalHistory(HealthCardID cip) {
        return TestData.medicalHistoryWithoutReports(cip);
    }
}
