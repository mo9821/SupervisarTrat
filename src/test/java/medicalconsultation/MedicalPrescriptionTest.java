package medicalconsultation;

import data.DigitalSignature;
import data.ePrescripCode;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import medicalconsultation.exceptions.ProductAlreadyInPrescriptionException;
import medicalconsultation.exceptions.ProductNotInPrescriptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;
import java.util.List;
import java.util.stream.Stream;

import static doubles.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MedicalPrescription")
class MedicalPrescriptionTest {

    /** Pauta completa: momento, duración, dosis, frecuencia, unidad e instrucciones. */
    private static String[] metforminGuidelines() {
        return new String[]{"DURINGBREAKFAST", "90", "1", "12", "HOUR", "Tomar con alimentos"};
    }

    /** Pauta sin instrucciones (el sexto dato es opcional). */
    private static String[] atorvastatinGuidelines() {
        return new String[]{"AFTERDINNER", "180", "0.5", "1", "DAY"};
    }

    private MedicalPrescription prescription;

    @BeforeEach
    void setUp() throws IncorrectParametersException {
        prescription = new MedicalPrescription(CIP, FAMILY_DOCTOR, ILLNESS);
    }

    private void addMetforminAndAtorvastatin() throws Exception {
        prescription.addLine(METFORMIN, metforminGuidelines(), 2);
        prescription.addLine(ATORVASTATIN, atorvastatinGuidelines(), 1);
    }

    @Nested
    @DisplayName("Constructor")
    class Constructor {

        @Test
        @DisplayName("Inicializa paciente, médico y enfermedad; sin líneas, código, fechas ni firma")
        void initializesEmptyPrescription() {
            assertAll(
                    () -> assertEquals(CIP, prescription.getCip()),
                    () -> assertEquals(FAMILY_DOCTOR, prescription.getMembShipNumb()),
                    () -> assertEquals(ILLNESS, prescription.getIllness()),
                    () -> assertTrue(prescription.getPrescriptionLines().isEmpty()),
                    () -> assertNull(prescription.getPrescCode()),
                    () -> assertNull(prescription.getPrescDate()),
                    () -> assertNull(prescription.getEndDate()),
                    () -> assertNull(prescription.getESign()));
        }

        @Test
        @DisplayName("Un CIP null lanza IncorrectParametersException")
        void nullCipThrows() {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(null, FAMILY_DOCTOR, ILLNESS));
        }

        @ParameterizedTest(name = "nº colegiado {0}")
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        @DisplayName("Un número de colegiado no positivo lanza IncorrectParametersException")
        void nonPositiveMembershipNumberThrows(int membershipNumber) {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(CIP, membershipNumber, ILLNESS));
        }

        @ParameterizedTest(name = "enfermedad \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Una enfermedad null o en blanco lanza IncorrectParametersException")
        void blankIllnessThrows(String illness) {
            assertThrows(IncorrectParametersException.class,
                    () -> new MedicalPrescription(CIP, FAMILY_DOCTOR, illness));
        }
    }

    @Nested
    @DisplayName("addLine")
    class AddLine {

        @Test
        @DisplayName("Crea una línea con la pauta interpretada y la cantidad indicada")
        void addsLineWithParsedGuideline() throws Exception {
            prescription.addLine(METFORMIN, metforminGuidelines(), 2);

            PrescriptionLine line = prescription.getPrescriptionLine(METFORMIN);
            TakingGuideline expected = new TakingGuideline(dayMoment.DURINGBREAKFAST, 90, 1, 12, FqUnit.HOUR,
                    "Tomar con alimentos");
            assertEquals(METFORMIN, line.getProductID());
            assertEquals(expected, line.getTakingGuideline());
            assertEquals(2, line.getQuantity());
        }

        @Test
        @DisplayName("Las instrucciones específicas son opcionales (pauta de 5 datos)")
        void instructionsAreOptional() throws Exception {
            prescription.addLine(ATORVASTATIN, atorvastatinGuidelines(), 1);
            TakingGuideline guideline = prescription.getPrescriptionLine(ATORVASTATIN).getTakingGuideline();
            assertEquals(0.5f, guideline.getPosology().getDose());
            assertFalse(guideline.hasInstructions());
        }

        @Test
        @DisplayName("Varias líneas se conservan en el orden de inserción")
        void keepsInsertionOrder() throws Exception {
            prescription.addLine(SITAGLIPTIN, metforminGuidelines(), 1);
            addMetforminAndAtorvastatin();
            List<PrescriptionLine> lines = prescription.getPrescriptionLines();
            assertEquals(List.of(SITAGLIPTIN, METFORMIN, ATORVASTATIN),
                    lines.stream().map(PrescriptionLine::getProductID).toList());
        }

        @Test
        @DisplayName("Un producto ya prescrito lanza ProductAlreadyInPrescriptionException y no altera la línea")
        void duplicatedProductThrows() throws Exception {
            prescription.addLine(METFORMIN, metforminGuidelines(), 2);
            assertThrows(ProductAlreadyInPrescriptionException.class,
                    () -> prescription.addLine(METFORMIN, atorvastatinGuidelines(), 5));
            assertEquals(1, prescription.getPrescriptionLines().size());
            assertEquals(2, prescription.getPrescriptionLine(METFORMIN).getQuantity());
            assertEquals(12f, prescription.getPrescriptionLine(METFORMIN).getTakingGuideline().getPosology().getFreq());
        }

        @Test
        @DisplayName("Un producto null lanza IncorrectParametersException")
        void nullProductThrows() {
            assertThrows(IncorrectParametersException.class,
                    () -> prescription.addLine(null, metforminGuidelines(), 1));
        }

        @ParameterizedTest(name = "cantidad {0}")
        @ValueSource(ints = {0, -1})
        @DisplayName("Una cantidad no positiva lanza IncorrectParametersException y no añade la línea")
        void nonPositiveQuantityThrows(int quantity) {
            assertThrows(IncorrectParametersException.class,
                    () -> prescription.addLine(METFORMIN, metforminGuidelines(), quantity));
            assertFalse(prescription.containsProduct(METFORMIN));
        }

        @Test
        @DisplayName("Una pauta null lanza IncorrectTakingGuidelinesException")
        void nullGuidelinesThrow() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> prescription.addLine(METFORMIN, null, 1));
        }

        static Stream<Arguments> incorrectGuidelines() {
            return Stream.of(
                    Arguments.of("sin datos", new String[]{}),
                    Arguments.of("4 datos (incompleta)", new String[]{"AFTERLUNCH", "30", "1", "24"}),
                    Arguments.of("7 datos", new String[]{"AFTERLUNCH", "30", "1", "24", "HOUR", "x", "y"}),
                    Arguments.of("momento del día ausente", new String[]{null, "30", "1", "24", "HOUR"}),
                    Arguments.of("duración en blanco", new String[]{"AFTERLUNCH", " ", "1", "24", "HOUR"}),
                    Arguments.of("momento del día desconocido", new String[]{"MIDNIGHT", "30", "1", "24", "HOUR"}),
                    Arguments.of("duración no numérica", new String[]{"AFTERLUNCH", "treinta", "1", "24", "HOUR"}),
                    Arguments.of("dosis negativa", new String[]{"AFTERLUNCH", "30", "-1", "24", "HOUR"}),
                    Arguments.of("frecuencia cero", new String[]{"AFTERLUNCH", "30", "1", "0", "HOUR"}),
                    Arguments.of("unidad de frecuencia desconocida", new String[]{"AFTERLUNCH", "30", "1", "1", "YEAR"}));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("incorrectGuidelines")
        @DisplayName("Una pauta incorrecta o incompleta lanza IncorrectTakingGuidelinesException y no añade la línea")
        void incorrectGuidelinesThrow(String description, String[] guidelines) {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> prescription.addLine(METFORMIN, guidelines, 1));
            assertTrue(prescription.getPrescriptionLines().isEmpty());
        }

        @Test
        @DisplayName("Un producto eliminado puede volver a añadirse")
        void removedProductCanBeAddedAgain() throws Exception {
            prescription.addLine(METFORMIN, metforminGuidelines(), 2);
            prescription.removeLine(METFORMIN);
            prescription.addLine(METFORMIN, atorvastatinGuidelines(), 4);
            assertEquals(4, prescription.getPrescriptionLine(METFORMIN).getQuantity());
        }
    }

    @Nested
    @DisplayName("modifyDoseInLine")
    class ModifyDoseInLine {

        @BeforeEach
        void addLines() throws Exception {
            addMetforminAndAtorvastatin();
        }

        @Test
        @DisplayName("Reemplaza la dosis y mantiene el resto de la pauta y de la línea")
        void replacesOnlyTheDose() throws Exception {
            prescription.modifyDoseInLine(METFORMIN, 2.5f);

            PrescriptionLine line = prescription.getPrescriptionLine(METFORMIN);
            TakingGuideline expected = new TakingGuideline(dayMoment.DURINGBREAKFAST, 90, 2.5f, 12, FqUnit.HOUR,
                    "Tomar con alimentos");
            assertEquals(expected, line.getTakingGuideline());
            assertEquals(2, line.getQuantity());
        }

        @Test
        @DisplayName("No afecta a las demás líneas")
        void doesNotAffectOtherLines() throws Exception {
            prescription.modifyDoseInLine(METFORMIN, 2.5f);
            assertEquals(0.5f, prescription.getPrescriptionLine(ATORVASTATIN).getTakingGuideline().getPosology().getDose());
        }

        @Test
        @DisplayName("Un producto que no está en la prescripción lanza ProductNotInPrescriptionException")
        void unknownProductThrows() {
            assertThrows(ProductNotInPrescriptionException.class,
                    () -> prescription.modifyDoseInLine(UNKNOWN_PRODUCT, 2));
        }

        @Test
        @DisplayName("Un producto null lanza ProductNotInPrescriptionException")
        void nullProductThrows() {
            assertThrows(ProductNotInPrescriptionException.class, () -> prescription.modifyDoseInLine(null, 2));
        }

        @Test
        @DisplayName("Un producto ya eliminado lanza ProductNotInPrescriptionException")
        void removedProductThrows() throws Exception {
            prescription.removeLine(METFORMIN);
            assertThrows(ProductNotInPrescriptionException.class, () -> prescription.modifyDoseInLine(METFORMIN, 2));
        }

        @ParameterizedTest(name = "dosis {0}")
        @ValueSource(floats = {0f, -1f, Float.NaN, Float.POSITIVE_INFINITY})
        @DisplayName("Una dosis incorrecta lanza IncorrectTakingGuidelinesException y conserva la anterior")
        void incorrectDoseKeepsPreviousDose(float dose) throws Exception {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> prescription.modifyDoseInLine(METFORMIN, dose));
            assertEquals(1f, prescription.getPrescriptionLine(METFORMIN).getTakingGuideline().getPosology().getDose());
        }
    }

    @Test
    @DisplayName("modifyDoseInLine en una prescripción vacía lanza ProductNotInPrescriptionException")
    void modifyDoseInEmptyPrescriptionThrows() {
        assertThrows(ProductNotInPrescriptionException.class, () -> prescription.modifyDoseInLine(METFORMIN, 1));
    }

    @Nested
    @DisplayName("removeLine")
    class RemoveLine {

        @BeforeEach
        void addLines() throws Exception {
            addMetforminAndAtorvastatin();
        }

        @Test
        @DisplayName("Elimina la línea del producto y conserva las demás")
        void removesOnlyThatLine() throws Exception {
            prescription.removeLine(METFORMIN);
            assertFalse(prescription.containsProduct(METFORMIN));
            assertTrue(prescription.containsProduct(ATORVASTATIN));
            assertEquals(1, prescription.getPrescriptionLines().size());
        }

        @Test
        @DisplayName("Puede eliminar todas las líneas")
        void canRemoveEveryLine() throws Exception {
            prescription.removeLine(METFORMIN);
            prescription.removeLine(ATORVASTATIN);
            assertTrue(prescription.getPrescriptionLines().isEmpty());
        }

        @Test
        @DisplayName("Un producto que no está en la prescripción lanza ProductNotInPrescriptionException")
        void unknownProductThrows() {
            assertThrows(ProductNotInPrescriptionException.class, () -> prescription.removeLine(UNKNOWN_PRODUCT));
            assertEquals(2, prescription.getPrescriptionLines().size());
        }

        @Test
        @DisplayName("Un producto null lanza ProductNotInPrescriptionException")
        void nullProductThrows() {
            assertThrows(ProductNotInPrescriptionException.class, () -> prescription.removeLine(null));
        }

        @Test
        @DisplayName("Eliminar dos veces el mismo producto lanza ProductNotInPrescriptionException")
        void removingTwiceThrows() throws Exception {
            prescription.removeLine(METFORMIN);
            assertThrows(ProductNotInPrescriptionException.class, () -> prescription.removeLine(METFORMIN));
        }
    }

    @Test
    @DisplayName("removeLine en una prescripción vacía lanza ProductNotInPrescriptionException")
    void removeLineInEmptyPrescriptionThrows() {
        assertThrows(ProductNotInPrescriptionException.class, () -> prescription.removeLine(METFORMIN));
    }

    @Nested
    @DisplayName("Consultas de líneas")
    class Queries {

        @BeforeEach
        void addLines() throws Exception {
            addMetforminAndAtorvastatin();
        }

        @Test
        @DisplayName("containsProduct indica si el producto está prescrito")
        void containsProduct() {
            assertTrue(prescription.containsProduct(METFORMIN));
            assertFalse(prescription.containsProduct(UNKNOWN_PRODUCT));
            assertFalse(prescription.containsProduct(null));
        }

        @Test
        @DisplayName("getPrescriptionLine de un producto no prescrito lanza ProductNotInPrescriptionException")
        void getUnknownLineThrows() {
            assertThrows(ProductNotInPrescriptionException.class,
                    () -> prescription.getPrescriptionLine(UNKNOWN_PRODUCT));
        }

        @Test
        @DisplayName("La lista de líneas no es modificable")
        void linesAreNotModifiable() {
            List<PrescriptionLine> lines = prescription.getPrescriptionLines();
            assertThrows(UnsupportedOperationException.class, lines::clear);
            assertEquals(2, prescription.getPrescriptionLines().size());
        }

        @Test
        @DisplayName("La lista de líneas es una instantánea: no cambia con modificaciones posteriores")
        void linesAreASnapshot() throws Exception {
            List<PrescriptionLine> before = prescription.getPrescriptionLines();
            prescription.removeLine(METFORMIN);
            assertEquals(2, before.size());
        }
    }

    @Nested
    @DisplayName("Código, fechas y firma")
    class CodeDatesAndSignature {

        @Test
        @DisplayName("Guarda el código de prescripción y la firma electrónica")
        void storesCodeAndSignature() throws Exception {
            ePrescripCode code = new ePrescripCode("CT0000012345");
            DigitalSignature signature = new DigitalSignature(new byte[]{1, 2, 3});
            prescription.setPrescCode(code);
            prescription.setESign(signature);
            assertEquals(code, prescription.getPrescCode());
            assertEquals(signature, prescription.getESign());
        }

        @Test
        @DisplayName("Guarda las fechas de prescripción y de finalización")
        void storesDates() {
            prescription.setPrescDate(new Date(1_000L));
            prescription.setEndDate(new Date(2_000L));
            assertEquals(new Date(1_000L), prescription.getPrescDate());
            assertEquals(new Date(2_000L), prescription.getEndDate());
        }

        @Test
        @DisplayName("Modificar la fecha recibida no altera la prescripción (copia defensiva)")
        void settersCopyDates() {
            Date prescDate = new Date(1_000L);
            Date endDate = new Date(2_000L);
            prescription.setPrescDate(prescDate);
            prescription.setEndDate(endDate);
            prescDate.setTime(9_999L);
            endDate.setTime(9_999L);
            assertEquals(new Date(1_000L), prescription.getPrescDate());
            assertEquals(new Date(2_000L), prescription.getEndDate());
        }

        @Test
        @DisplayName("Modificar la fecha devuelta no altera la prescripción (copia defensiva)")
        void gettersCopyDates() {
            prescription.setPrescDate(new Date(1_000L));
            prescription.setEndDate(new Date(2_000L));
            prescription.getPrescDate().setTime(9_999L);
            prescription.getEndDate().setTime(9_999L);
            assertEquals(new Date(1_000L), prescription.getPrescDate());
            assertEquals(new Date(2_000L), prescription.getEndDate());
        }
    }

    @Test
    @DisplayName("toString muestra la enfermedad y los productos prescritos")
    void toStringShowsIllnessAndProducts() throws Exception {
        addMetforminAndAtorvastatin();
        String text = prescription.toString();
        assertTrue(text.contains(ILLNESS) && text.contains(METFORMIN.getProductCode())
                && text.contains(ATORVASTATIN.getProductCode()));
    }

    @Test
    @DisplayName("toString indica si la prescripción está firmada")
    void toStringShowsWhetherItIsSigned() throws Exception {
        assertTrue(prescription.toString().contains("signed=false"));
        prescription.setESign(new DigitalSignature(new byte[]{1}));
        assertTrue(prescription.toString().contains("signed=true"));
    }
}
