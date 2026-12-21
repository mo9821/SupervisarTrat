package medicalconsultation;

import doubles.AgendaSuccessDouble.AppointmentRequest;
import doubles.HNSSuccessDouble;
import doubles.TestData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

import static doubles.TestData.*;
import static medicalconsultation.ConsultationTerminal.DIAGN_TEST_ASSESSMENT_PREFIX;
import static medicalconsultation.ConsultationTerminal.MEDICAL_ASSESSMENT_PREFIX;
import static medicalconsultation.UseCaseStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** El caso de uso «Supervisar tratamiento» de principio a fin, y la configuración del terminal. */
@DisplayName("ConsultationTerminal · caso de uso completo")
class ConsultationTerminalUseCaseTest extends ConsultationTerminalTestBase {

    @Test
    @DisplayName("Escenario principal completo, evento a evento, en el orden del DSS")
    void completeScenario() throws Exception {
        terminal.initRevision(CIP, ILLNESS);
        terminal.getLastDiagnTest();
        terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT);
        terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT);
        terminal.initMedicalPrescriptionEdition();
        terminal.removeLine(ATORVASTATIN);
        terminal.confirmDecision('s');
        terminal.modifyDoseInLine(METFORMIN, NEW_METFORMIN_DOSE);
        terminal.enterMedicineWithGuidelines(SITAGLIPTIN, sitagliptinGuidelines(), SITAGLIPTIN_PACKAGES);
        terminal.enterTreatmentEndingDate(treatmentEndDate());
        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();
        MedicalPrescription validated = terminal.sendHistoryAndPrescription();
        terminal.accessMedicalScheduling();
        terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
        terminal.finishRevision();

        assertAll("prescripción registrada en el HNS",
                () -> assertEquals(NEW_TREATMENT_CODE, validated.getPrescCode()),
                () -> assertEquals(List.of(METFORMIN, SITAGLIPTIN), validated.getPrescriptionLines().stream()
                        .map(PrescriptionLine::getProductID).toList()),
                () -> assertEquals(NEW_METFORMIN_DOSE, validated.getPrescriptionLine(METFORMIN)
                        .getTakingGuideline().getPosology().getDose()),
                () -> assertEquals(treatmentEndDate(), validated.getEndDate()),
                () -> assertEquals(doctorSignature(), validated.getESign()));
        assertEquals(String.join(MedicalHistory.ANNOTATION_SEPARATOR, HISTORY_BACKGROUND,
                        DIAGN_TEST_ASSESSMENT_PREFIX + DIAGN_TEST_ASSESSMENT, MEDICAL_ASSESSMENT_PREFIX + MEDICAL_ASSESSMENT),
                hns.getSentHistory().getHistory(), "HCE enviada al HNS");
        assertEquals(new AppointmentRequest(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS),
                agenda.getLastRequest(), "cita registrada en la agenda");
        assertNull(terminal.getMedicalHistory(), "el terminal queda libre");
    }

    @Test
    @DisplayName("Escenario mínimo: se omiten los pasos opcionales y no se modifica ninguna línea")
    void minimalScenario() throws Exception {
        terminal.initRevision(CIP, ILLNESS);
        terminal.initMedicalPrescriptionEdition();
        terminal.enterTreatmentEndingDate(treatmentEndDate());
        terminal.finishMedicalPrescriptionEdition();
        terminal.stampeeSignature();
        MedicalPrescription validated = terminal.sendHistoryAndPrescription();
        terminal.accessMedicalScheduling();
        terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
        terminal.finishRevision();

        assertEquals(List.of(METFORMIN, ATORVASTATIN), validated.getPrescriptionLines().stream()
                .map(PrescriptionLine::getProductID).toList());
        assertEquals(HISTORY_BACKGROUND, hns.getSentHistory().getHistory());
    }

    @Test
    @DisplayName("El terminal atiende dos revisiones consecutivas")
    void twoConsecutiveRevisions() throws Exception {
        advanceTo(REVISION_FINISHED);
        advanceTo(REVISION_FINISHED);
        assertEquals(2, hns.getSendCount());
        assertEquals(2, agenda.getSchedulingDownloads());
    }

    @Nested
    @DisplayName("Configuración del terminal")
    class Configuration {

        @Test
        @DisplayName("Sin la agenda inyectada, accessMedicalScheduling lanza IllegalStateException")
        void requiresTheAgenda() throws Exception {
            ConsultationTerminal withoutAgenda = new ConsultationTerminal(TestData.FIXED_CLOCK,
                    new PrintStream(OutputStream.nullOutputStream()));
            withoutAgenda.setHealthNationalService(new HNSSuccessDouble());
            withoutAgenda.setDoctorSignature(doctorSignature());
            UseCaseStep.advance(withoutAgenda, PRESCRIPTION_SENT);

            assertThrows(IllegalStateException.class, withoutAgenda::accessMedicalScheduling);
        }

        @Test
        @DisplayName("No se pueden inyectar servicios null")
        void rejectsNullServices() {
            assertThrows(NullPointerException.class, () -> terminal.setHealthNationalService(null));
            assertThrows(NullPointerException.class, () -> terminal.setMedicalAppointmentsScheduling(null));
        }

        @Test
        @DisplayName("El reloj y la pantalla son obligatorios")
        void requiresClockAndScreen() {
            PrintStream screen = new PrintStream(OutputStream.nullOutputStream());
            assertThrows(NullPointerException.class, () -> new ConsultationTerminal(null, screen));
            assertThrows(NullPointerException.class, () -> new ConsultationTerminal(TestData.FIXED_CLOCK, null));
        }

        @Test
        @DisplayName("El constructor por defecto crea un terminal operativo")
        void defaultConstructor() throws Exception {
            ConsultationTerminal defaultTerminal = new ConsultationTerminal();
            defaultTerminal.setHealthNationalService(new HNSSuccessDouble());
            defaultTerminal.initRevision(CIP, ILLNESS);
            assertEquals(CIP, defaultTerminal.getMedicalHistory().getCip());
        }
    }
}
