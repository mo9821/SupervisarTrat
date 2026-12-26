package medicalconsultation;

import medicalconsultation.exceptions.ProceduralException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static doubles.TestData.*;
import static medicalconsultation.UseCaseStep.END_DATE_ENTERED;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;
import static org.junit.jupiter.params.provider.EnumSource.Mode.INCLUDE;

/** Control exhaustivo del orden de los eventos de entrada (precondiciones del caso de uso). */
@DisplayName("ConsultationTerminal · orden de los eventos (ProceduralException)")
class ConsultationTerminalProceduralTest extends ConsultationTerminalTestBase {

    @Nested
    @DisplayName("Un evento fuera de orden lanza ProceduralException")
    class OutOfOrder {

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"REVISION_INITIATED", "DIAGN_TEST_CONSULTED",
                "DIAGN_TEST_ASSESSED", "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("getLastDiagnTest")
        void getLastDiagnTest(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::getLastDiagnTest);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"DIAGN_TEST_CONSULTED", "DIAGN_TEST_ASSESSED",
                "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("enterDiagnTestAssess")
        void enterDiagnTestAssess(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"REVISION_INITIATED", "DIAGN_TEST_CONSULTED",
                "DIAGN_TEST_ASSESSED", "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("enterMedicalAssessInHistory")
        void enterMedicalAssessInHistory(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"REVISION_INITIATED", "DIAGN_TEST_CONSULTED",
                "DIAGN_TEST_ASSESSED", "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("initMedicalPrescriptionEdition")
        void initMedicalPrescriptionEdition(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::initMedicalPrescriptionEdition);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"EDITION_STARTED", "REMOVAL_CONFIRMED",
                "DOSE_MODIFIED", "MEDICINE_ENTERED", "END_DATE_ENTERED"})
        @DisplayName("removeLine")
        void removeLine(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.removeLine(METFORMIN));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"REMOVAL_REQUESTED"})
        @DisplayName("confirmDecision")
        void confirmDecision(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.confirmDecision('y'));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"EDITION_STARTED", "REMOVAL_CONFIRMED",
                "DOSE_MODIFIED", "MEDICINE_ENTERED", "END_DATE_ENTERED"})
        @DisplayName("modifyDoseInLine")
        void modifyDoseInLine(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.modifyDoseInLine(METFORMIN, NEW_METFORMIN_DOSE));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"EDITION_STARTED", "REMOVAL_CONFIRMED",
                "DOSE_MODIFIED", "MEDICINE_ENTERED", "END_DATE_ENTERED"})
        @DisplayName("enterMedicineWithGuidelines")
        void enterMedicineWithGuidelines(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class,
                    () -> terminal.enterMedicineWithGuidelines(UNKNOWN_PRODUCT, sitagliptinGuidelines(), 1));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"EDITION_STARTED", "REMOVAL_CONFIRMED",
                "DOSE_MODIFIED", "MEDICINE_ENTERED"})
        @DisplayName("enterTreatmentEndingDate (sólo con el periodo de tratamiento pendiente de establecer)")
        void enterTreatmentEndingDate(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.enterTreatmentEndingDate(treatmentEndDate()));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"END_DATE_ENTERED"})
        @DisplayName("finishMedicalPrescriptionEdition")
        void finishMedicalPrescriptionEdition(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"EDITION_FINISHED"})
        @DisplayName("stampeeSignature")
        void stampeeSignature(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::stampeeSignature);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"PRESCRIPTION_SIGNED"})
        @DisplayName("sendHistoryAndPrescription")
        void sendHistoryAndPrescription(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::sendHistoryAndPrescription);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"PRESCRIPTION_SENT", "SCHEDULING_ACCESSED"})
        @DisplayName("accessMedicalScheduling")
        void accessMedicalScheduling(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::accessMedicalScheduling);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"SCHEDULING_ACCESSED"})
        @DisplayName("setNextRevision")
        void setNextRevision(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.setNextRevision(nextRevisionDate(),
                    NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"SCHEDULING_ACCESSED"})
        @DisplayName("setNextRevision(día, hora)")
        void setNextRevisionWithDateAndHour(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, () -> terminal.setNextRevision(nextRevisionDate(),
                    NEXT_REVISION_TIME));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = EXCLUDE, names = {"NEXT_REVISION_SET"})
        @DisplayName("finishRevision")
        void finishRevision(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertThrows(ProceduralException.class, terminal::finishRevision);
        }
    }

    @Nested
    @DisplayName("Un evento se admite en todos sus pasos permitidos")
    class InOrder {

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(UseCaseStep.class)
        @DisplayName("initRevision (sin precondiciones: una nueva revisión sustituye a la anterior)")
        void initRevision(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertDoesNotThrow(() -> terminal.initRevision(CIP, ILLNESS));
            assertEquals(CIP, terminal.getMedicalHistory().getCip());
            // el caso de uso vuelve a empezar: ni la consulta del informe ni la firma se arrastran
            assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT));
            assertThrows(ProceduralException.class, terminal::stampeeSignature);
            assertDoesNotThrow(terminal::initMedicalPrescriptionEdition);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = INCLUDE, names = {"REVISION_INITIATED", "DIAGN_TEST_CONSULTED",
                "DIAGN_TEST_ASSESSED", "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("getLastDiagnTest, enterMedicalAssessInHistory e initMedicalPrescriptionEdition")
        void historyReviewEvents(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertDoesNotThrow(terminal::getLastDiagnTest);
            assertDoesNotThrow(() -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT));
            assertDoesNotThrow(terminal::initMedicalPrescriptionEdition);
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = INCLUDE, names = {"DIAGN_TEST_CONSULTED", "DIAGN_TEST_ASSESSED",
                "MEDICAL_ASSESSMENT_ENTERED"})
        @DisplayName("enterDiagnTestAssess")
        void enterDiagnTestAssess(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertDoesNotThrow(() -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = INCLUDE, names = {"EDITION_STARTED", "REMOVAL_CONFIRMED",
                "DOSE_MODIFIED", "MEDICINE_ENTERED"})
        @DisplayName("modifyDoseInLine, enterMedicineWithGuidelines, enterTreatmentEndingDate y removeLine")
        void editionEvents(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertDoesNotThrow(() -> terminal.modifyDoseInLine(METFORMIN, 3));
            assertDoesNotThrow(() -> terminal.enterMedicineWithGuidelines(UNKNOWN_PRODUCT, sitagliptinGuidelines(), 1));
            assertDoesNotThrow(() -> terminal.enterTreatmentEndingDate(treatmentEndDate()));
            assertDoesNotThrow(() -> terminal.removeLine(METFORMIN));
        }

        @Test
        @DisplayName("Con el periodo ya establecido se admiten el resto de eventos de edición")
        void editionEventsOnceTheEndDateIsEntered() throws Exception {
            advanceTo(END_DATE_ENTERED);
            assertDoesNotThrow(() -> terminal.modifyDoseInLine(METFORMIN, 3));
            assertDoesNotThrow(() -> terminal.enterMedicineWithGuidelines(UNKNOWN_PRODUCT, sitagliptinGuidelines(), 1));
            assertDoesNotThrow(() -> terminal.removeLine(METFORMIN));
        }

        @ParameterizedTest(name = "tras {0}")
        @EnumSource(value = UseCaseStep.class, mode = INCLUDE, names = {"PRESCRIPTION_SENT", "SCHEDULING_ACCESSED"})
        @DisplayName("accessMedicalScheduling")
        void accessMedicalScheduling(UseCaseStep step) throws Exception {
            advanceTo(step);
            assertDoesNotThrow(terminal::accessMedicalScheduling);
        }
    }
}
