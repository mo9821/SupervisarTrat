package medicalconsultation;

import medicalconsultation.exceptions.IncorrectParametersException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import static doubles.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MedicalReport")
class MedicalReportTest {

    private static final String TECHNICIAN = "Laura Puig";
    private static final String RESULTS = "HbA1c 7,9 %: control glucémico insuficiente";

    private MedicalReport report;

    @BeforeEach
    void setUp() throws IncorrectParametersException {
        report = new MedicalReport(CIP, FAMILY_DOCTOR, ILLNESS);
    }

    @Nested
    @DisplayName("Constructores")
    class Constructors {

        @Test
        @DisplayName("Inicializa los datos obligatorios y deja vacíos los opcionales")
        void initializesMandatoryData() {
            assertAll(
                    () -> assertEquals(CIP, report.getCip()),
                    () -> assertEquals(FAMILY_DOCTOR, report.getMembShipNumb()),
                    () -> assertEquals(ILLNESS, report.getIllness()),
                    () -> assertNull(report.getNameTech()),
                    () -> assertNull(report.getResultsAssesm()),
                    () -> assertNull(report.getResultsGraphic()),
                    () -> assertFalse(report.hasResultsGraphic()),
                    () -> assertEquals("", report.getOtherObserv()));
        }

        @Test
        @DisplayName("Un CIP null lanza IncorrectParametersException")
        void nullCipThrows() {
            assertThrows(IncorrectParametersException.class, () -> new MedicalReport(null, FAMILY_DOCTOR, ILLNESS));
        }

        @ParameterizedTest(name = "nº colegiado {0}")
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        @DisplayName("Un número de colegiado no positivo lanza IncorrectParametersException")
        void nonPositiveMembershipNumberThrows(int membershipNumber) {
            assertThrows(IncorrectParametersException.class, () -> new MedicalReport(CIP, membershipNumber, ILLNESS));
        }

        @ParameterizedTest(name = "enfermedad \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("Una enfermedad null o en blanco lanza IncorrectParametersException")
        void blankIllnessThrows(String illness) {
            assertThrows(IncorrectParametersException.class, () -> new MedicalReport(CIP, FAMILY_DOCTOR, illness));
        }

        @Test
        @DisplayName("El constructor completo incorpora técnico y resultados")
        void fullConstructorInitializesResults() throws IncorrectParametersException {
            MedicalReport full = new MedicalReport(CIP, FAMILY_DOCTOR, ILLNESS, TECHNICIAN, RESULTS);
            assertEquals(TECHNICIAN, full.getNameTech());
            assertEquals(RESULTS, full.getResultsAssesm());
            assertTrue(full.isComplete());
        }

        @ParameterizedTest(name = "texto \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"  "})
        @DisplayName("El constructor completo rechaza técnico o resultados vacíos")
        void fullConstructorRejectsBlankData(String blank) {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalReport(CIP, FAMILY_DOCTOR, ILLNESS, blank, RESULTS));
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalReport(CIP, FAMILY_DOCTOR, ILLNESS, TECHNICIAN, blank));
        }
    }

    @Nested
    @DisplayName("Setters")
    class Setters {

        @Test
        @DisplayName("setNameTech y setResultsAssesm incorporan técnico y valoración")
        void settersStoreResults() throws IncorrectParametersException {
            report.setNameTech(TECHNICIAN);
            report.setResultsAssesm(RESULTS);
            assertEquals(TECHNICIAN, report.getNameTech());
            assertEquals(RESULTS, report.getResultsAssesm());
        }

        @ParameterizedTest(name = "texto \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Un técnico o una valoración vacíos lanzan excepción y no modifican el informe")
        void blankValuesAreRejected(String blank) throws IncorrectParametersException {
            report.setNameTech(TECHNICIAN);
            report.setResultsAssesm(RESULTS);
            assertThrows(IncorrectParametersException.class, () -> report.setNameTech(blank));
            assertThrows(IncorrectParametersException.class, () -> report.setResultsAssesm(blank));
            assertEquals(TECHNICIAN, report.getNameTech());
            assertEquals(RESULTS, report.getResultsAssesm());
        }

        @Test
        @DisplayName("La información gráfica es opcional y puede añadirse o eliminarse")
        void graphicIsOptional() {
            Graphics graphic = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB).createGraphics();
            report.setResultsGraphic(graphic);
            assertSame(graphic, report.getResultsGraphic());
            assertTrue(report.hasResultsGraphic());
            report.setResultsGraphic(null);
            assertFalse(report.hasResultsGraphic());
            graphic.dispose();
        }

        @Test
        @DisplayName("setOtherObserv guarda las observaciones (null equivale a ninguna)")
        void otherObservations() {
            report.setOtherObserv("Repetir en 3 meses");
            assertEquals("Repetir en 3 meses", report.getOtherObserv());
            report.setOtherObserv(null);
            assertEquals("", report.getOtherObserv());
        }
    }

    @Nested
    @DisplayName("Completitud")
    class Completeness {

        @Test
        @DisplayName("Un informe recién creado no está completo")
        void newReportIsIncomplete() {
            assertFalse(report.isComplete());
        }

        @Test
        @DisplayName("Sólo con el técnico no está completo")
        void onlyTechnicianIsIncomplete() throws IncorrectParametersException {
            report.setNameTech(TECHNICIAN);
            assertFalse(report.isComplete());
        }

        @Test
        @DisplayName("Sólo con la valoración no está completo")
        void onlyResultsIsIncomplete() throws IncorrectParametersException {
            report.setResultsAssesm(RESULTS);
            assertFalse(report.isComplete());
        }

        @Test
        @DisplayName("Con técnico y valoración está completo")
        void technicianAndResultsAreComplete() throws IncorrectParametersException {
            report.setNameTech(TECHNICIAN);
            report.setResultsAssesm(RESULTS);
            assertTrue(report.isComplete());
        }
    }

    @Test
    @DisplayName("toString muestra los datos del informe")
    void toStringShowsReportData() throws IncorrectParametersException {
        report.setNameTech(TECHNICIAN);
        report.setResultsAssesm(RESULTS);
        String text = report.toString();
        assertTrue(text.contains(ILLNESS) && text.contains(TECHNICIAN) && text.contains(RESULTS)
                && text.contains(CIP.getPersonalID()));
    }

    @Test
    @DisplayName("toString indica si el informe incluye información gráfica")
    void toStringShowsWhetherThereIsAGraphic() {
        assertTrue(report.toString().contains("resultsGraphic=no"));
        Graphics graphic = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB).createGraphics();
        report.setResultsGraphic(graphic);
        assertTrue(report.toString().contains("resultsGraphic=sí"));
        graphic.dispose();
    }
}
