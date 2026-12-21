package medicalconsultation;

import medicalconsultation.exceptions.IncorrectParametersException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static doubles.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MedicalHistory")
class MedicalHistoryTest {

    private MedicalHistory history;

    @BeforeEach
    void setUp() throws IncorrectParametersException {
        history = new MedicalHistory(CIP, FAMILY_DOCTOR);
    }

    private static MedicalReport reportFor(String results) throws IncorrectParametersException {
        return new MedicalReport(CIP, FAMILY_DOCTOR, ILLNESS, "Laura Puig", results);
    }

    @Nested
    @DisplayName("Constructor")
    class Constructor {

        @Test
        @DisplayName("Inicializa paciente y médico; la historia empieza vacía y sin informes")
        void initializesEmptyHistory() {
            assertAll(
                    () -> assertEquals(CIP, history.getCip()),
                    () -> assertEquals(FAMILY_DOCTOR, history.getMembShipNumb()),
                    () -> assertEquals("", history.getHistory()),
                    () -> assertTrue(history.getMedicalReports().isEmpty()),
                    () -> assertTrue(history.getLastMedicalReport().isEmpty()));
        }

        @Test
        @DisplayName("Un CIP null lanza IncorrectParametersException")
        void nullCipThrows() {
            assertThrows(IncorrectParametersException.class, () -> new MedicalHistory(null, FAMILY_DOCTOR));
        }

        @ParameterizedTest(name = "nº colegiado {0}")
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        @DisplayName("Un número de colegiado no positivo lanza IncorrectParametersException")
        void nonPositiveMembershipNumberThrows(int membershipNumber) {
            assertThrows(IncorrectParametersException.class, () -> new MedicalHistory(CIP, membershipNumber));
        }
    }

    @Nested
    @DisplayName("addMedicalHistoryAnnotations")
    class Annotations {

        @Test
        @DisplayName("La primera anotación pasa a ser el contenido de la historia")
        void firstAnnotation() throws IncorrectParametersException {
            history.addMedicalHistoryAnnotations("Paciente estable");
            assertEquals("Paciente estable", history.getHistory());
        }

        @Test
        @DisplayName("Las anotaciones se acumulan en orden, separadas por saltos de línea")
        void annotationsAreAppendedInOrder() throws IncorrectParametersException {
            history.addMedicalHistoryAnnotations("Primera");
            history.addMedicalHistoryAnnotations("Segunda");
            history.addMedicalHistoryAnnotations("Tercera");
            assertEquals("Primera\nSegunda\nTercera", history.getHistory());
        }

        @ParameterizedTest(name = "anotación \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\n"})
        @DisplayName("Una anotación null o en blanco lanza excepción y no altera la historia")
        void blankAnnotationIsRejected(String annotation) throws IncorrectParametersException {
            history.addMedicalHistoryAnnotations("Previa");
            assertThrows(IncorrectParametersException.class, () -> history.addMedicalHistoryAnnotations(annotation));
            assertEquals("Previa", history.getHistory());
        }
    }

    @Nested
    @DisplayName("setNewDoctor")
    class NewDoctor {

        @Test
        @DisplayName("Modifica el médico de familia del paciente")
        void changesFamilyDoctor() throws IncorrectParametersException {
            history.setNewDoctor(OTHER_DOCTOR);
            assertEquals(OTHER_DOCTOR, history.getMembShipNumb());
        }

        @ParameterizedTest(name = "nº colegiado {0}")
        @ValueSource(ints = {0, -280512})
        @DisplayName("Un número no positivo lanza excepción y conserva el médico anterior")
        void invalidDoctorIsRejected(int membershipNumber) {
            assertThrows(IncorrectParametersException.class, () -> history.setNewDoctor(membershipNumber));
            assertEquals(FAMILY_DOCTOR, history.getMembShipNumb());
        }
    }

    @Nested
    @DisplayName("Informes de pruebas diagnósticas")
    class Reports {

        @Test
        @DisplayName("Un informe añadido pasa a ser el último informe")
        void addedReportIsTheLastOne() throws IncorrectParametersException {
            MedicalReport report = reportFor("Resultados normales");
            history.addMedicalReport(report);
            assertEquals(List.of(report), history.getMedicalReports());
            assertSame(report, history.getLastMedicalReport().orElseThrow());
        }

        @Test
        @DisplayName("Con varios informes, el último es el añadido más recientemente")
        void lastReportIsTheMostRecent() throws IncorrectParametersException {
            MedicalReport older = reportFor("Analítica de enero");
            MedicalReport newer = reportFor("Analítica de marzo");
            history.addMedicalReport(older);
            history.addMedicalReport(newer);
            assertEquals(List.of(older, newer), history.getMedicalReports());
            assertSame(newer, history.getLastMedicalReport().orElseThrow());
        }

        @Test
        @DisplayName("Un informe de otro paciente lanza IncorrectParametersException y no se añade")
        void reportOfAnotherPatientIsRejected() throws IncorrectParametersException {
            MedicalReport foreign = new MedicalReport(OTHER_CIP, FAMILY_DOCTOR, ILLNESS);
            assertThrows(IncorrectParametersException.class, () -> history.addMedicalReport(foreign));
            assertTrue(history.getMedicalReports().isEmpty());
        }

        @Test
        @DisplayName("Un informe null lanza IncorrectParametersException")
        void nullReportIsRejected() {
            assertThrows(IncorrectParametersException.class, () -> history.addMedicalReport(null));
        }

        @Test
        @DisplayName("La lista de informes no permite modificar la HCE desde fuera")
        void reportListIsNotModifiable() throws IncorrectParametersException {
            history.addMedicalReport(reportFor("Resultados normales"));
            List<MedicalReport> reports = history.getMedicalReports();
            assertThrows(UnsupportedOperationException.class, reports::clear);
            assertEquals(1, history.getMedicalReports().size());
        }
    }

    @Test
    @DisplayName("toString muestra el paciente y las anotaciones")
    void toStringShowsPatientAndAnnotations() throws IncorrectParametersException {
        history.addMedicalHistoryAnnotations("Paciente estable");
        assertTrue(history.toString().contains(CIP.getPersonalID()));
        assertTrue(history.toString().contains("Paciente estable"));
    }
}
