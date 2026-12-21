package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Posology")
class PosologyTest {

    private Posology posology;

    @BeforeEach
    void setUp() throws IncorrectTakingGuidelinesException {
        posology = new Posology(1.5f, 8, FqUnit.HOUR);
    }

    @Nested
    @DisplayName("Constructor")
    class Constructor {

        @Test
        @DisplayName("Inicializa dosis, frecuencia y unidad de frecuencia")
        void initializesAttributes() {
            assertAll(
                    () -> assertEquals(1.5f, posology.getDose()),
                    () -> assertEquals(8f, posology.getFreq()),
                    () -> assertEquals(FqUnit.HOUR, posology.getFreqUnit()));
        }

        @ParameterizedTest(name = "unidad {0}")
        @EnumSource(FqUnit.class)
        @DisplayName("Acepta todas las unidades de frecuencia")
        void acceptsEveryFrequencyUnit(FqUnit unit) throws IncorrectTakingGuidelinesException {
            assertEquals(unit, new Posology(1, 1, unit).getFreqUnit());
        }

        @Test
        @DisplayName("Acepta el menor valor positivo representable (límite inferior)")
        void acceptsSmallestPositiveValues() throws IncorrectTakingGuidelinesException {
            Posology tiny = new Posology(Float.MIN_VALUE, Float.MIN_VALUE, FqUnit.DAY);
            assertEquals(Float.MIN_VALUE, tiny.getDose());
            assertEquals(Float.MIN_VALUE, tiny.getFreq());
        }

        @ParameterizedTest(name = "dosis {0}")
        @ValueSource(floats = {0f, -0f, -1f, -0.25f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY})
        @DisplayName("Una dosis no positiva o no finita lanza IncorrectTakingGuidelinesException")
        void invalidDoseThrows(float dose) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> new Posology(dose, 8, FqUnit.HOUR));
        }

        @ParameterizedTest(name = "frecuencia {0}")
        @ValueSource(floats = {0f, -1f, -24f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY})
        @DisplayName("Una frecuencia no positiva o no finita lanza IncorrectTakingGuidelinesException")
        void invalidFrequencyThrows(float freq) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> new Posology(1, freq, FqUnit.HOUR));
        }

        @Test
        @DisplayName("Una unidad de frecuencia null lanza IncorrectTakingGuidelinesException")
        void nullFrequencyUnitThrows() {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> new Posology(1, 8, null));
        }
    }

    @Nested
    @DisplayName("Setters")
    class Setters {

        @Test
        @DisplayName("setDose modifica la dosis")
        void setDoseModifiesDose() throws IncorrectTakingGuidelinesException {
            posology.setDose(2.5f);
            assertEquals(2.5f, posology.getDose());
        }

        @ParameterizedTest(name = "dosis {0}")
        @ValueSource(floats = {0f, -3f, Float.NaN, Float.POSITIVE_INFINITY})
        @DisplayName("setDose con un valor inválido lanza excepción y no modifica la dosis")
        void setInvalidDoseKeepsPreviousValue(float dose) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> posology.setDose(dose));
            assertEquals(1.5f, posology.getDose());
        }

        @Test
        @DisplayName("setFreq modifica la frecuencia")
        void setFreqModifiesFrequency() throws IncorrectTakingGuidelinesException {
            posology.setFreq(12);
            assertEquals(12f, posology.getFreq());
        }

        @ParameterizedTest(name = "frecuencia {0}")
        @ValueSource(floats = {0f, -8f, Float.NaN, Float.NEGATIVE_INFINITY})
        @DisplayName("setFreq con un valor inválido lanza excepción y no modifica la frecuencia")
        void setInvalidFrequencyKeepsPreviousValue(float freq) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> posology.setFreq(freq));
            assertEquals(8f, posology.getFreq());
        }

        @Test
        @DisplayName("setFreqUnit modifica la unidad de frecuencia")
        void setFreqUnitModifiesUnit() throws IncorrectTakingGuidelinesException {
            posology.setFreqUnit(FqUnit.DAY);
            assertEquals(FqUnit.DAY, posology.getFreqUnit());
        }

        @Test
        @DisplayName("setFreqUnit(null) lanza excepción y no modifica la unidad")
        void setNullFrequencyUnitKeepsPreviousValue() {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> posology.setFreqUnit(null));
            assertEquals(FqUnit.HOUR, posology.getFreqUnit());
        }
    }

    @Nested
    @DisplayName("Igualdad y representación")
    class Equality {

        @Test
        @DisplayName("Dos posologías con los mismos valores son iguales y comparten hashCode")
        void sameValuesAreEqual() throws IncorrectTakingGuidelinesException {
            Posology same = new Posology(1.5f, 8, FqUnit.HOUR);
            assertEquals(posology, same);
            assertEquals(posology.hashCode(), same.hashCode());
        }

        @Test
        @DisplayName("Posologías que difieren en dosis, frecuencia o unidad no son iguales")
        void differentValuesAreNotEqual() throws IncorrectTakingGuidelinesException {
            assertAll(
                    () -> assertNotEquals(posology, new Posology(2, 8, FqUnit.HOUR)),
                    () -> assertNotEquals(posology, new Posology(1.5f, 12, FqUnit.HOUR)),
                    () -> assertNotEquals(posology, new Posology(1.5f, 8, FqUnit.DAY)));
        }

        @Test
        @DisplayName("equals es reflexivo")
        void equalsIsReflexive() {
            assertEquals(posology, posology);
        }

        @Test
        @DisplayName("Una posología no es igual a null ni a un objeto de otro tipo")
        @SuppressWarnings("ConstantConditions")
        void notEqualToNullOrOtherType() {
            assertFalse(posology.equals(null));
            assertFalse(posology.equals("Posology"));
        }

        @Test
        @DisplayName("toString muestra dosis, frecuencia y unidad")
        void toStringShowsValues() {
            assertEquals("Posology{dose=1.5, freq=8.0, freqUnit=HOUR}", posology.toString());
        }
    }
}
