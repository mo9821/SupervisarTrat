package medicalconsultation;

import data.ProductID;
import medicalconsultation.exceptions.IncorrectEndingDateException;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import medicalconsultation.exceptions.ProceduralException;
import medicalconsultation.exceptions.ProductAlreadyInPrescriptionException;
import medicalconsultation.exceptions.ProductNotInPrescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;
import java.util.stream.Stream;

import static doubles.TestData.*;
import static medicalconsultation.ConsultationTerminal.MIN_TREATMENT_DAYS;
import static medicalconsultation.UseCaseStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pasos 10-16 del DSS: edición de la prescripción médica (eliminar con confirmación, modificar. */
@DisplayName("ConsultationTerminal · edición de la prescripción (pasos 10-16)")
class ConsultationTerminalPrescriptionEditionTest extends ConsultationTerminalTestBase {

    private MedicalPrescription prescription() {
        return terminal.getMedicalPrescription();
    }

    private PrescriptionLine lineOf(ProductID product) throws ProductNotInPrescriptionException {
        return prescription().getPrescriptionLine(product);
    }

    private float doseOf(ProductID product) throws ProductNotInPrescriptionException {
        return lineOf(product).getTakingGuideline().getPosology().getDose();
    }

    @Nested
    @DisplayName("initMedicalPrescriptionEdition")
    class InitMedicalPrescriptionEdition {

        @Test
        @DisplayName("Abre la edición mostrando la prescripción vigente")
        void opensEditionShowingThePrescription() throws Exception {
            advanceTo(MEDICAL_ASSESSMENT_ENTERED);
            clearScreen();

            terminal.initMedicalPrescriptionEdition();

            assertTrue(screenOutput().contains(METFORMIN.getProductCode()));
            assertDoesNotThrow(() -> terminal.modifyDoseInLine(METFORMIN, NEW_METFORMIN_DOSE));
        }

        @Test
        @DisplayName("Puede iniciarse justo después de initRevision (valoraciones opcionales)")
        void canStartRightAfterInitRevision() throws Exception {
            advanceTo(REVISION_INITIATED);
            assertDoesNotThrow(terminal::initMedicalPrescriptionEdition);
        }

        @Test
        @DisplayName("Una vez iniciada la edición ya no se admiten valoraciones en la HCE")
        void closesTheHistoryAssessment() throws Exception {
            advanceTo(EDITION_STARTED);
            assertThrows(ProceduralException.class, () -> terminal.enterMedicalAssessInHistory(MEDICAL_ASSESSMENT));
            assertThrows(ProceduralException.class, terminal::getLastDiagnTest);
        }
    }

    @Nested
    @DisplayName("removeLine")
    class RemoveLine {

        @BeforeEach
        void startEdition() throws Exception {
            advanceTo(EDITION_STARTED);
            clearScreen();
        }

        @Test
        @DisplayName("Solicita confirmación y todavía no elimina la línea")
        void asksForConfirmation() {
            assertDoesNotThrow(() -> terminal.removeLine(ATORVASTATIN));
            assertTrue(screenOutput().contains("Confirma"));
            assertTrue(screenOutput().contains(ATORVASTATIN.getProductCode()));
            assertTrue(prescription().containsProduct(ATORVASTATIN));
        }

        @Test
        @DisplayName("Un producto que no está en la prescripción lanza ProductNotInPrescriptionException")
        void unknownProduct() {
            assertThrows(ProductNotInPrescriptionException.class, () -> terminal.removeLine(UNKNOWN_PRODUCT));
            assertThrows(ProceduralException.class, () -> terminal.confirmDecision('y'),
                    "no debe quedar ninguna eliminación pendiente");
        }

        @Test
        @DisplayName("Un producto null lanza ProductNotInPrescriptionException")
        void nullProduct() {
            assertThrows(ProductNotInPrescriptionException.class, () -> terminal.removeLine(null));
        }

        @Test
        @DisplayName("Con una eliminación pendiente de confirmar no se admite ningún otro evento de edición")
        void pendingDecisionBlocksEdition() throws Exception {
            terminal.removeLine(ATORVASTATIN);
            assertAll(
                    () -> assertThrows(ProceduralException.class, () -> terminal.removeLine(METFORMIN)),
                    () -> assertThrows(ProceduralException.class, () -> terminal.modifyDoseInLine(METFORMIN, 2)),
                    () -> assertThrows(ProceduralException.class, () -> terminal.enterMedicineWithGuidelines(
                            SITAGLIPTIN, sitagliptinGuidelines(), 1)),
                    () -> assertThrows(ProceduralException.class,
                            () -> terminal.enterTreatmentEndingDate(treatmentEndDate())),
                    () -> assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition));
        }
    }

    @Nested
    @DisplayName("confirmDecision")
    class ConfirmDecision {

        @BeforeEach
        void requestRemoval() throws Exception {
            advanceTo(REMOVAL_REQUESTED);
            clearScreen();
        }

        @ParameterizedTest(name = "respuesta ''{0}''")
        @ValueSource(chars = {'y', 'Y', 's', 'S'})
        @DisplayName("Una respuesta afirmativa elimina la línea y conserva las demás")
        void affirmativeAnswerRemovesTheLine(char answer) throws Exception {
            terminal.confirmDecision(answer);
            assertFalse(prescription().containsProduct(ATORVASTATIN));
            assertTrue(prescription().containsProduct(METFORMIN));
            assertTrue(screenOutput().contains("eliminada"));
        }

        @ParameterizedTest(name = "respuesta ''{0}''")
        @ValueSource(chars = {'n', 'N'})
        @DisplayName("Una respuesta negativa cancela la eliminación y permite seguir editando")
        void negativeAnswerKeepsTheLine(char answer) throws Exception {
            terminal.confirmDecision(answer);
            assertTrue(prescription().containsProduct(ATORVASTATIN));
            assertDoesNotThrow(() -> terminal.modifyDoseInLine(ATORVASTATIN, 1));
        }

        @ParameterizedTest(name = "respuesta ''{0}''")
        @ValueSource(chars = {'x', ' ', '1', '?'})
        @DisplayName("Una respuesta no válida lanza IncorrectParametersException y la decisión sigue pendiente")
        void invalidAnswerKeepsTheDecisionPending(char answer) throws Exception {
            assertThrows(IncorrectParametersException.class, () -> terminal.confirmDecision(answer));
            assertTrue(prescription().containsProduct(ATORVASTATIN));
            assertThrows(ProceduralException.class, () -> terminal.modifyDoseInLine(METFORMIN, 2));

            terminal.confirmDecision('s');
            assertFalse(prescription().containsProduct(ATORVASTATIN));
        }

        @Test
        @DisplayName("Una vez resuelta, una nueva confirmación lanza ProceduralException")
        void cannotConfirmTwice() throws Exception {
            terminal.confirmDecision('y');
            assertThrows(ProceduralException.class, () -> terminal.confirmDecision('y'));
        }
    }

    @Test
    @DisplayName("confirmDecision sin ninguna eliminación pendiente lanza ProceduralException")
    void confirmDecisionWithoutPendingRemoval() throws Exception {
        advanceTo(EDITION_STARTED);
        assertThrows(ProceduralException.class, () -> terminal.confirmDecision('y'));
    }

    @Nested
    @DisplayName("modifyDoseInLine")
    class ModifyDoseInLine {

        @BeforeEach
        void removeAtorvastatin() throws Exception {
            advanceTo(REMOVAL_CONFIRMED);
        }

        @Test
        @DisplayName("Reemplaza la dosis y mantiene el resto de la pauta y la cantidad")
        void replacesTheDose() throws Exception {
            terminal.modifyDoseInLine(METFORMIN, NEW_METFORMIN_DOSE);

            PrescriptionLine line = lineOf(METFORMIN);
            assertEquals(new TakingGuideline(dayMoment.DURINGBREAKFAST, 90, NEW_METFORMIN_DOSE, 12, FqUnit.HOUR,
                    "Tomar con alimentos"), line.getTakingGuideline());
            assertEquals(2, line.getQuantity());
        }

        @Test
        @DisplayName("Un producto inexistente, null o ya eliminado lanza ProductNotInPrescriptionException")
        void productNotInPrescription() {
            assertAll(
                    () -> assertThrows(ProductNotInPrescriptionException.class,
                            () -> terminal.modifyDoseInLine(UNKNOWN_PRODUCT, 2)),
                    () -> assertThrows(ProductNotInPrescriptionException.class,
                            () -> terminal.modifyDoseInLine(null, 2)),
                    () -> assertThrows(ProductNotInPrescriptionException.class,
                            () -> terminal.modifyDoseInLine(ATORVASTATIN, 2)));
        }

        @ParameterizedTest(name = "dosis {0}")
        @ValueSource(floats = {0f, -1f, Float.NaN, Float.POSITIVE_INFINITY})
        @DisplayName("Una dosis incorrecta lanza IncorrectTakingGuidelinesException y conserva la anterior")
        void incorrectDose(float dose) throws Exception {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> terminal.modifyDoseInLine(METFORMIN, dose));
            assertEquals(1f, doseOf(METFORMIN));
        }
    }

    @Nested
    @DisplayName("enterMedicineWithGuidelines")
    class EnterMedicineWithGuidelines {

        @BeforeEach
        void modifyMetforminDose() throws Exception {
            advanceTo(DOSE_MODIFIED);
        }

        @Test
        @DisplayName("Crea la línea del nuevo medicamento con su pauta y cantidad")
        void createsANewLine() throws Exception {
            terminal.enterMedicineWithGuidelines(SITAGLIPTIN, sitagliptinGuidelines(), SITAGLIPTIN_PACKAGES);

            PrescriptionLine line = lineOf(SITAGLIPTIN);
            assertEquals(new TakingGuideline(dayMoment.BEFORELUNCH, 90, 1, 1, FqUnit.DAY, "No masticar"),
                    line.getTakingGuideline());
            assertEquals(SITAGLIPTIN_PACKAGES, line.getQuantity());
            assertEquals(2, prescription().getPrescriptionLines().size());
        }

        @Test
        @DisplayName("Un producto ya prescrito lanza ProductAlreadyInPrescriptionException y no altera su línea")
        void productAlreadyInPrescription() throws Exception {
            assertThrows(ProductAlreadyInPrescriptionException.class,
                    () -> terminal.enterMedicineWithGuidelines(METFORMIN, sitagliptinGuidelines(), 5));
            assertEquals(NEW_METFORMIN_DOSE, doseOf(METFORMIN));
            assertEquals(2, lineOf(METFORMIN).getQuantity());
        }

        static Stream<Arguments> incorrectGuidelines() {
            return Stream.of(
                    Arguments.of("pauta null", null),
                    Arguments.of("pauta incompleta (4 datos)", new String[]{"BEFORELUNCH", "90", "1", "1"}),
                    Arguments.of("dato obligatorio vacío", new String[]{"BEFORELUNCH", "", "1", "1", "DAY"}),
                    Arguments.of("momento del día desconocido", new String[]{"BRUNCH", "90", "1", "1", "DAY"}),
                    Arguments.of("posología incorrecta", new String[]{"BEFORELUNCH", "90", "0", "1", "DAY"}),
                    Arguments.of("unidad desconocida", new String[]{"BEFORELUNCH", "90", "1", "1", "CENTURY"}));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("incorrectGuidelines")
        @DisplayName("Una pauta incorrecta o incompleta lanza IncorrectTakingGuidelinesException y no crea la línea")
        void incorrectGuidelines(String description, String[] guidelines) {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> terminal.enterMedicineWithGuidelines(SITAGLIPTIN, guidelines, 1));
            assertFalse(prescription().containsProduct(SITAGLIPTIN));
        }

        @Test
        @DisplayName("Un producto null lanza IncorrectParametersException")
        void nullProduct() {
            assertThrows(IncorrectParametersException.class,
                    () -> terminal.enterMedicineWithGuidelines(null, sitagliptinGuidelines(), 1));
        }

        @ParameterizedTest(name = "cantidad {0}")
        @ValueSource(ints = {0, -3})
        @DisplayName("Una cantidad de envases no positiva lanza IncorrectParametersException y no crea la línea")
        void nonPositiveQuantity(int quantity) {
            assertThrows(IncorrectParametersException.class,
                    () -> terminal.enterMedicineWithGuidelines(SITAGLIPTIN, sitagliptinGuidelines(), quantity));
            assertFalse(prescription().containsProduct(SITAGLIPTIN));
        }

        @Test
        @DisplayName("Un medicamento eliminado en esta edición puede volver a introducirse")
        void removedMedicineCanBeEnteredAgain() throws Exception {
            terminal.enterMedicineWithGuidelines(ATORVASTATIN, new String[]{"AFTERDINNER", "30", "1", "1", "DAY"}, 1);
            assertEquals(1f, doseOf(ATORVASTATIN));
        }
    }

    @Nested
    @DisplayName("enterTreatmentEndingDate")
    class EnterTreatmentEndingDate {

        @BeforeEach
        void enterNewMedicine() throws Exception {
            advanceTo(MEDICINE_ENTERED);
        }

        @Test
        @DisplayName("Establece la fecha actual como fecha de prescripción y la fecha de finalización indicada")
        void setsPrescriptionAndEndDates() throws Exception {
            terminal.enterTreatmentEndingDate(treatmentEndDate());
            assertEquals(Date.from(NOW), prescription().getPrescDate());
            assertEquals(treatmentEndDate(), prescription().getEndDate());
        }

        @Test
        @DisplayName("Acepta la fecha más cercana permitida (límite: " + MIN_TREATMENT_DAYS + " días)")
        void acceptsTheClosestAllowedDate() throws Exception {
            terminal.enterTreatmentEndingDate(dateIn(MIN_TREATMENT_DAYS));
            assertEquals(dateIn(MIN_TREATMENT_DAYS), prescription().getEndDate());
        }

        @ParameterizedTest(name = "dentro de {0} días")
        @ValueSource(ints = {-365, -1, 0, 1, MIN_TREATMENT_DAYS - 1})
        @DisplayName("Una fecha pasada, actual o demasiado cercana lanza IncorrectEndingDateException")
        void tooEarlyDate(int days) {
            assertThrows(IncorrectEndingDateException.class, () -> terminal.enterTreatmentEndingDate(dateIn(days)));
            assertEquals(dateIn(-90), prescription().getPrescDate(), "las fechas no deben cambiar");
            assertEquals(dateIn(2), prescription().getEndDate(), "las fechas no deben cambiar");
        }

        @Test
        @DisplayName("Una fecha null lanza IncorrectEndingDateException")
        void nullDate() {
            assertThrows(IncorrectEndingDateException.class, () -> terminal.enterTreatmentEndingDate(null));
        }

        @Test
        @DisplayName("Con el periodo ya establecido lanza ProceduralException y conserva la fecha introducida")
        void periodAlreadyEstablished() throws Exception {
            terminal.enterTreatmentEndingDate(treatmentEndDate());
            assertThrows(ProceduralException.class, () -> terminal.enterTreatmentEndingDate(dateIn(120)));
            assertThrows(ProceduralException.class, () -> terminal.enterTreatmentEndingDate(dateIn(-1)));
            assertEquals(treatmentEndDate(), prescription().getEndDate());
        }

        @Test
        @DisplayName("Una fecha incorrecta no establece el periodo: puede reintentarse con una correcta")
        void incorrectDateCanBeRetried() throws Exception {
            assertThrows(IncorrectEndingDateException.class, () -> terminal.enterTreatmentEndingDate(dateIn(-1)));
            assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition);
            terminal.enterTreatmentEndingDate(treatmentEndDate());
            assertEquals(treatmentEndDate(), prescription().getEndDate());
            assertDoesNotThrow(terminal::finishMedicalPrescriptionEdition);
        }
    }

    @Nested
    @DisplayName("finishMedicalPrescriptionEdition")
    class FinishMedicalPrescriptionEdition {

        @Test
        @DisplayName("Muestra la HCE y la prescripción en sólo lectura y cierra la edición")
        void showsReadOnlyScreensAndClosesTheEdition() throws Exception {
            advanceTo(END_DATE_ENTERED);
            clearScreen();

            terminal.finishMedicalPrescriptionEdition();

            String screen = screenOutput();
            assertTrue(screen.contains(MEDICAL_ASSESSMENT), screen);
            assertTrue(screen.contains(SITAGLIPTIN.getProductCode()), screen);
            assertThrows(ProceduralException.class, () -> terminal.modifyDoseInLine(METFORMIN, 3));
        }

        @Test
        @DisplayName("Sin fecha de finalización lanza ProceduralException y la edición continúa")
        void requiresTheEndingDate() throws Exception {
            advanceTo(MEDICINE_ENTERED);
            assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition);
            assertDoesNotThrow(() -> terminal.modifyDoseInLine(METFORMIN, 3));
        }

        @Test
        @DisplayName("Una fecha de finalización rechazada no cuenta como introducida")
        void rejectedEndingDateDoesNotCount() throws Exception {
            advanceTo(MEDICINE_ENTERED);
            assertThrows(IncorrectEndingDateException.class, () -> terminal.enterTreatmentEndingDate(dateIn(0)));
            assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition);
        }

        @Test
        @DisplayName("Con una eliminación pendiente de confirmar lanza ProceduralException")
        void notWithAPendingDecision() throws Exception {
            advanceTo(END_DATE_ENTERED);
            terminal.removeLine(METFORMIN);
            assertThrows(ProceduralException.class, terminal::finishMedicalPrescriptionEdition);
        }
    }
}
