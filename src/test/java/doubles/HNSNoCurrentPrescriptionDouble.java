package doubles;

import data.HealthCardID;
import medicalconsultation.MedicalPrescription;
import services.exceptions.AnyCurrentPrescriptionException;

/** Doble del HNS: el paciente existe, pero no tiene ninguna prescripción vigente para la enfermedad. */
public class HNSNoCurrentPrescriptionDouble extends HNSSuccessDouble {

    @Override
    public MedicalPrescription getMedicalPrescription(HealthCardID cip, String illness)
            throws AnyCurrentPrescriptionException {
        throw new AnyCurrentPrescriptionException("Sin prescripción vigente para " + illness);
    }
}
