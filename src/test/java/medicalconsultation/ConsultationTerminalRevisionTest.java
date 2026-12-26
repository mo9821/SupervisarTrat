package medicalconsultation;

import doubles.HNSConnectionFailureDouble;
import doubles.HNSCorruptedReportDouble;
import doubles.HNSNoCurrentPrescriptionDouble;
import doubles.HNSSuccessDouble;
import doubles.HNSUnregisteredPatientDouble;
import doubles.HNSWithoutDiagnosticReportDouble;
import doubles.TestData;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.MedicalReportCorruptedException;
import medicalconsultation.exceptions.ProceduralException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;

import java.io.PrintStream;
import java.io.OutputStream;
import java.net.ConnectException;

import static doubles.TestData.*;
import static medicalconsultation.ConsultationTerminal.DIAGN_TEST_ASSESSMENT_PREFIX;
import static medicalconsultation.ConsultationTerminal.MEDICAL_ASSESSMENT_PREFIX;
import static medicalconsultation.UseCaseStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pasos 1-9 del DSS: inicio de la revisión, consulta del informe de la última prueba diagnóstica. */
@DisplayName("ConsultationTerminal · revisión de la HCE (pasos 1-9)")
class ConsultationTerminalRevisionTest extends ConsultationTerminalTestBase {

    
    private void assertNoRevisionInProgress() {
        assertNull(terminal.getMedicalHistory());
        assertNull(terminal.getMedicalPrescription());
        assertThrows(ProceduralException.class, () -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT));
    }

    @Nested
    @DisplayName("initRevision")
    class InitRevision {

        @Test
        @DisplayName("Descarga del HNS la HCE y la prescripción del paciente para la enfermedad")
        void downloadsHistoryAndPrescription() throws Exception {
            terminal.initRevision(CIP, ILLNESS);

            assertEquals(CIP, hns.getRequestedCip());
            assertEquals(ILLNESS, hns.getRequestedIllness());
            MedicalHistory history = terminal.getMedicalHistory();
            MedicalPrescription prescription = terminal.getMedicalPrescription();
            assertEquals(CIP, history.getCip());
            assertEquals(HISTORY_BACKGROUND, history.getHistory());
            assertEquals(ILLNESS, prescription.getIllness());
            assertEquals(CURRENT_CODE, prescription.getPrescCode());
            assertTrue(prescription.containsProduct(METFORMIN) && prescription.containsProduct(ATORVASTATIN));
        }

        @Test
        @DisplayName("Un fallo de conexión con el HNS lanza ConnectException y no inicia la revisión")
        void connectionFailure() {
            terminal.setHealthNationalService(new HNSConnectionFailureDouble());
            assertThrows(ConnectException.class, () -> terminal.initRevision(CIP, ILLNESS));
            assertNoRevisionInProgress();
        }

        @Test
        @DisplayName("Un paciente no registrado lanza HealthCardIDException y no inicia la revisión")
        void unregisteredPatient() {
            terminal.setHealthNationalService(new HNSUnregisteredPatientDouble());
            assertThrows(HealthCardIDException.class, () -> terminal.initRevision(CIP, ILLNESS));
            assertNoRevisionInProgress();
        }

        @Test
        @DisplayName("Sin prescripción vigente lanza AnyCurrentPrescriptionException y no conserva la HCE descargada")
        void noCurrentPrescription() {
            terminal.setHealthNationalService(new HNSNoCurrentPrescriptionDouble());
            assertThrows(AnyCurrentPrescriptionException.class, () -> terminal.initRevision(CIP, ILLNESS));
            assertNoRevisionInProgress();
        }

        @Test
        @DisplayName("Tras un fallo del HNS la revisión puede iniciarse de nuevo")
        void canBeRetriedAfterAFailure() throws Exception {
            terminal.setHealthNationalService(new HNSConnectionFailureDouble());
            assertThrows(ConnectException.class, () -> terminal.initRevision(CIP, ILLNESS));

            terminal.setHealthNationalService(hns);
            terminal.initRevision(CIP, ILLNESS);
            assertEquals(CIP, terminal.getMedicalHistory().getCip());
        }

        @Test
        @DisplayName("Un CIP null lanza IncorrectParametersException sin contactar con el HNS")
        void nullCip() {
            assertThrows(IncorrectParametersException.class, () -> terminal.initRevision(null, ILLNESS));
            assertNull(hns.getRequestedCip());
            assertNoRevisionInProgress();
        }

        @ParameterizedTest(name = "enfermedad \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Una enfermedad null o en blanco lanza IncorrectParametersException sin contactar con el HNS")
        void blankIllness(String illness) {
            assertThrows(IncorrectParametersException.class, () -> terminal.initRevision(CIP, illness));
            assertNull(hns.getRequestedCip());
            assertNoRevisionInProgress();
        }

        @Test
        @DisplayName("Sin precondiciones (contrato): una nueva revisión sustituye a la que hubiera en curso")
        void newRevisionReplacesTheCurrentOne() throws Exception {
            advanceTo(REVISION_INITIATED);
            terminal.initRevision(OTHER_CIP, ILLNESS);
            assertEquals(OTHER_CIP, terminal.getMedicalHistory().getCip());
        }

        @Test
        @DisplayName("Si la descarga de la nueva revisión falla se conserva la revisión en curso")
        void failedNewRevisionKeepsTheCurrentOne() throws Exception {
            advanceTo(REVISION_INITIATED);
            terminal.setHealthNationalService(new HNSConnectionFailureDouble());
            assertThrows(ConnectException.class, () -> terminal.initRevision(OTHER_CIP, ILLNESS));
            assertEquals(CIP, terminal.getMedicalHistory().getCip());
        }

        @Test
        @DisplayName("Sin el servicio HNS inyectado lanza IllegalStateException (error de configuración)")
        void requiresTheHealthNationalService() {
            ConsultationTerminal unconfigured = new ConsultationTerminal(TestData.FIXED_CLOCK,
                    new PrintStream(OutputStream.nullOutputStream()));
            assertThrows(IllegalStateException.class, () -> unconfigured.initRevision(CIP, ILLNESS));
        }
    }

    @Nested
    @DisplayName("getLastDiagnTest")
    class GetLastDiagnTest {

        @Test
        @DisplayName("Presenta en pantalla el informe de la última prueba diagnóstica")
        void showsTheLastReport() throws Exception {
            advanceTo(REVISION_INITIATED);
            clearScreen();

            terminal.getLastDiagnTest();

            String screen = screenOutput();
            assertTrue(screen.contains(DIAGN_RESULTS), screen);
            assertTrue(screen.contains(TECHNICIAN), screen);
        }

        @Test
        @DisplayName("Si la HCE no tiene informes lanza MedicalReportCorruptedException")
        void historyWithoutReports() throws Exception {
            terminal.setHealthNationalService(new HNSWithoutDiagnosticReportDouble());
            advanceTo(REVISION_INITIATED);
            assertThrows(MedicalReportCorruptedException.class, terminal::getLastDiagnTest);
        }

        @Test
        @DisplayName("Si el último informe está incompleto lanza MedicalReportCorruptedException y no lo muestra")
        void corruptedReport() throws Exception {
            terminal.setHealthNationalService(new HNSCorruptedReportDouble());
            advanceTo(REVISION_INITIATED);
            clearScreen();
            assertThrows(MedicalReportCorruptedException.class, terminal::getLastDiagnTest);
            assertEquals("", screenOutput());
        }

        @Test
        @DisplayName("Puede consultarse de nuevo mientras se valora la HCE")
        void canBeRepeated() throws Exception {
            advanceTo(MEDICAL_ASSESSMENT_ENTERED);
            clearScreen();
            terminal.getLastDiagnTest();
            assertTrue(screenOutput().contains(DIAGN_RESULTS));
        }
    }

    @Nested
    @DisplayName("enterDiagnTestAssess")
    class EnterDiagnTestAssess {

        @Test
        @DisplayName("Añade a la HCE la valoración de la prueba diagnóstica")
        void addsAssessmentToHistory() throws Exception {
            advanceTo(DIAGN_TEST_CONSULTED);

            terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT);

            assertEquals(HISTORY_BACKGROUND + MedicalHistory.ANNOTATION_SEPARATOR
                    + DIAGN_TEST_ASSESSMENT_PREFIX + DIAGN_TEST_ASSESSMENT, terminal.getMedicalHistory().getHistory());
        }

        @Test
        @DisplayName("Admite varias valoraciones, que se acumulan en la HCE")
        void severalAssessments() throws Exception {
            advanceTo(DIAGN_TEST_ASSESSED);
            terminal.enterDiagnTestAssess("Repetir la analítica en tres meses");
            String history = terminal.getMedicalHistory().getHistory();
            assertTrue(history.indexOf(DIAGN_TEST_ASSESSMENT) < history.indexOf("Repetir la analítica"));
        }

        @ParameterizedTest(name = "valoración \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"  "})
        @DisplayName("Una valoración vacía lanza IncorrectParametersException y no altera la HCE")
        void blankAssessment(String assessment) throws Exception {
            advanceTo(DIAGN_TEST_CONSULTED);
            assertThrows(IncorrectParametersException.class, () -> terminal.enterDiagnTestAssess(assessment));
            assertEquals(HISTORY_BACKGROUND, terminal.getMedicalHistory().getHistory());
        }

        @Test
        @DisplayName("Sin haber consultado el informe lanza ProceduralException")
        void requiresTheReportToBeConsulted() throws Exception {
            advanceTo(REVISION_INITIATED);
            assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT));
        }

        @Test
        @DisplayName("Si la consulta del informe falló lanza ProceduralException")
        void notAllowedAfterACorruptedReport() throws Exception {
            terminal.setHealthNationalService(new HNSCorruptedReportDouble());
            advanceTo(REVISION_INITIATED);
            assertThrows(MedicalReportCorruptedException.class, terminal::getLastDiagnTest);
            assertThrows(ProceduralException.class, () -> terminal.enterDiagnTestAssess(DIAGN_TEST_ASSESSMENT));
        }
    }

    @Nested
    @DisplayName("enterMedicalAssessInHistory")
    class EnterMedicalAssessInHistory {

        @Test
        @DisplayName("Añade la valoración de la revisión después de las anotaciones previas")
        void addsAssessmentAfterPreviousAnnotations() throws Exception {
            advanceTo(DIAGN_TEST_ASSESSED);

            terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT);

            String history = terminal.getMedicalHistory().getHistory();
            assertTrue(history.startsWith(HISTORY_BACKGROUND));
            assertTrue(history.endsWith(MEDICAL_ASSESSMENT_PREFIX + MEDICAL_ASSESSMENT));
            assertTrue(history.indexOf(DIAGN_TEST_ASSESSMENT) < history.indexOf(MEDICAL_ASSESSMENT));
        }

        @Test
        @DisplayName("Puede registrarse sin consultar la prueba diagnóstica (pasos 7-8 opcionales)")
        void diagnosticTestIsOptional() throws Exception {
            terminal.setHealthNationalService(new HNSWithoutDiagnosticReportDouble());
            advanceTo(REVISION_INITIATED);
            terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT);
            assertTrue(terminal.getMedicalHistory().getHistory().endsWith(MEDICAL_ASSESSMENT));
        }

        @ParameterizedTest(name = "valoración \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"\t"})
        @DisplayName("Una valoración vacía lanza IncorrectParametersException y no altera la HCE")
        void blankAssessment(String assessment) throws Exception {
            advanceTo(DIAGN_TEST_ASSESSED);
            String before = terminal.getMedicalHistory().getHistory();
            assertThrows(IncorrectParametersException.class, () -> terminal.enterMedicalAssessInHistory(assessment));
            assertEquals(before, terminal.getMedicalHistory().getHistory());
        }

        @Test
        @DisplayName("La HCE en revisión es la descargada para el paciente (sin mezclar pacientes)")
        void historyBelongsToThePatient() throws Exception {
            HNSSuccessDouble otherPatientHns = new HNSSuccessDouble();
            terminal.setHealthNationalService(otherPatientHns);
            terminal.initRevision(OTHER_CIP, OTHER_ILLNESS);
            terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT);
            assertEquals(OTHER_CIP, terminal.getMedicalHistory().getCip());
            assertEquals(OTHER_ILLNESS, terminal.getMedicalPrescription().getIllness());
        }
    }
}
