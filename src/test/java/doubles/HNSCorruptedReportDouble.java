package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalHistory;

/** Doble del HNS: el informe de la última prueba diagnóstica está incompleto (corrupto). */
public class HNSCorruptedReportDouble extends HNSSuccessDouble {

    @Override
    public MedicalHistory getMedicalHistory(HealthCardID cip) {
        return TestData.medicalHistoryWithIncompleteReport(cip);
    }
}
