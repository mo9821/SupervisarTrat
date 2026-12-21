package medicalconsultation;

import static doubles.TestData.*;

/**
 * Pasos del escenario principal de «Supervisar tratamiento», en el orden del DSS.
 * <p>
 * Cada paso sabe ejecutar su evento de entrada con datos válidos. Así, para probar un evento
 * basta con avanzar hasta el paso anterior ({@link #advance}), reproduciendo el progreso del
 * caso de uso tal y como pide el enunciado.
 */
enum UseCaseStep {

    NOT_STARTED(terminal -> {
    }),
    REVISION_INITIATED(terminal -> terminal.initRevision(CIP, ILLNESS)),
    DIAGN_TEST_CONSULTED(ConsultationTerminal::getLastDiagnTest),
    DIAGN_TEST_ASSESSED(terminal -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT)),
    MEDICAL_ASSESSMENT_ENTERED(terminal -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT)),
    EDITION_STARTED(ConsultationTerminal::initMedicalPrescriptionEdition),
    REMOVAL_REQUESTED(terminal -> terminal.removeLine(ATORVASTATIN)),
    REMOVAL_CONFIRMED(terminal -> terminal.confirmDecision('y')),
    DOSE_MODIFIED(terminal -> terminal.modifyDoseInLine(METFORMIN, NEW_METFORMIN_DOSE)),
    MEDICINE_ENTERED(terminal -> terminal.enterMedicineWithGuidelines(SITAGLIPTIN, sitagliptinGuidelines(),
            SITAGLIPTIN_PACKAGES)),
    END_DATE_ENTERED(terminal -> terminal.enterTreatmentEndingDate(treatmentEndDate())),
    EDITION_FINISHED(ConsultationTerminal::finishMedicalPrescriptionEdition),
    PRESCRIPTION_SIGNED(ConsultationTerminal::stampeeSignature),
    PRESCRIPTION_SENT(ConsultationTerminal::sendHistoryAndPrescription),
    SCHEDULING_ACCESSED(ConsultationTerminal::accessMedicalScheduling),
    NEXT_REVISION_SET(terminal -> terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR,
            CIP, ILLNESS)),
    REVISION_FINISHED(ConsultationTerminal::finishRevision);

    @FunctionalInterface
    interface InputEvent {
        void executeOn(ConsultationTerminal terminal) throws Exception;
    }

    private final InputEvent event;

    UseCaseStep(InputEvent event) {
        this.event = event;
    }

    /** Ejecuta en orden los eventos de todos los pasos hasta {@code target} (incluido). */
    static void advance(ConsultationTerminal terminal, UseCaseStep target) throws Exception {
        for (UseCaseStep step : values()) {
            step.event.executeOn(terminal);
            if (step == target) {
                return;
            }
        }
    }
}
