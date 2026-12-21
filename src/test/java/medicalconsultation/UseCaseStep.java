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
    MEDICAL_ASSESSMENT_ENTERED(terminal -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT));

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
