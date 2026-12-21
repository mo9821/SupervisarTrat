package medicalconsultation;

import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static doubles.TestData.METFORMIN;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PrescriptionLine")
class PrescriptionLineTest {

    private TakingGuideline guideline;
    private PrescriptionLine line;

    @BeforeEach
    void setUp() throws IncorrectTakingGuidelinesException, IncorrectParametersException {
        guideline = new TakingGuideline(dayMoment.DURINGBREAKFAST, 90, 1, 12, FqUnit.HOUR, null);
        line = new PrescriptionLine(METFORMIN, guideline, 3);
    }

    @Test
    @DisplayName("Inicializa producto, pauta y cantidad")
    void initializesAttributes() {
        assertAll(
                () -> assertEquals(METFORMIN, line.getProductID()),
                () -> assertSame(guideline, line.getTakingGuideline()),
                () -> assertEquals(3, line.getQuantity()));
    }

    @Test
    @DisplayName("Un producto null lanza IncorrectParametersException")
    void nullProductThrows() {
        assertThrows(IncorrectParametersException.class, () -> new PrescriptionLine(null, guideline, 3));
    }

    @Test
    @DisplayName("Una pauta null lanza IncorrectParametersException")
    void nullGuidelineThrows() {
        assertThrows(IncorrectParametersException.class, () -> new PrescriptionLine(METFORMIN, null, 3));
    }

    @ParameterizedTest(name = "cantidad {0}")
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    @DisplayName("Una cantidad de envases no positiva lanza IncorrectParametersException")
    void nonPositiveQuantityThrows(int quantity) {
        assertThrows(IncorrectParametersException.class, () -> new PrescriptionLine(METFORMIN, guideline, quantity));
    }

    @Test
    @DisplayName("Un único envase es una cantidad válida (límite inferior)")
    void singlePackageIsValid() throws IncorrectParametersException {
        assertEquals(1, new PrescriptionLine(METFORMIN, guideline, 1).getQuantity());
    }

    @Test
    @DisplayName("setQuantity modifica la cantidad de envases")
    void setQuantityModifiesQuantity() throws IncorrectParametersException {
        line.setQuantity(5);
        assertEquals(5, line.getQuantity());
    }

    @ParameterizedTest(name = "cantidad {0}")
    @ValueSource(ints = {0, -2})
    @DisplayName("setQuantity con una cantidad no positiva lanza excepción y conserva la anterior")
    void setInvalidQuantityKeepsPreviousValue(int quantity) {
        assertThrows(IncorrectParametersException.class, () -> line.setQuantity(quantity));
        assertEquals(3, line.getQuantity());
    }

    @Test
    @DisplayName("modifyDose reemplaza la dosis de la pauta de la línea")
    void modifyDoseChangesTheGuidelineDose() throws IncorrectTakingGuidelinesException {
        line.modifyDose(2);
        assertEquals(2f, line.getTakingGuideline().getPosology().getDose());
    }

    @ParameterizedTest(name = "dosis {0}")
    @ValueSource(floats = {0f, -1f, Float.NaN})
    @DisplayName("modifyDose con una dosis incorrecta lanza excepción y conserva la anterior")
    void modifyDoseWithIncorrectDoseKeepsPreviousDose(float dose) {
        assertThrows(IncorrectTakingGuidelinesException.class, () -> line.modifyDose(dose));
        assertEquals(1f, line.getTakingGuideline().getPosology().getDose());
    }

    @Test
    @DisplayName("toString muestra el producto, la cantidad y la pauta")
    void toStringShowsLineData() {
        String text = line.toString();
        assertTrue(text.contains(METFORMIN.getProductCode()) && text.contains("quantity=3")
                && text.contains("DURINGBREAKFAST"));
    }
}
