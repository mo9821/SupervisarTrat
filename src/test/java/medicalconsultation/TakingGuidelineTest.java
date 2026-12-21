package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TakingGuideline")
class TakingGuidelineTest {

    private static final String INSTRUCTIONS = "Tomar con un vaso de agua";

    private TakingGuideline guideline;

    @BeforeEach
    void setUp() throws IncorrectTakingGuidelinesException {
        guideline = new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, 1, 24, FqUnit.HOUR, INSTRUCTIONS);
    }

    @Nested
    @DisplayName("Constructores")
    class Constructors {

        @Test
        @DisplayName("Inicializa momento, duración, posología e instrucciones")
        void initializesAllAttributes() throws IncorrectTakingGuidelinesException {
            assertAll(
                    () -> assertEquals(dayMoment.AFTERBREAKFAST, guideline.getDayMoment()),
                    () -> assertEquals(30f, guideline.getDuration()),
                    () -> assertEquals(new Posology(1, 24, FqUnit.HOUR), guideline.getPosology()),
                    () -> assertEquals(INSTRUCTIONS, guideline.getInstructions()),
                    () -> assertTrue(guideline.hasInstructions()));
        }

        @Test
        @DisplayName("El constructor con Posology equivale al constructor del enunciado")
        void parameterObjectConstructorIsEquivalent() throws IncorrectTakingGuidelinesException {
            Posology posology = new Posology(1, 24, FqUnit.HOUR);
            assertEquals(guideline, new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, posology, INSTRUCTIONS));
        }

        @ParameterizedTest(name = "momento {0}")
        @EnumSource(dayMoment.class)
        @DisplayName("Acepta todos los momentos del día")
        void acceptsEveryDayMoment(dayMoment moment) throws IncorrectTakingGuidelinesException {
            assertEquals(moment, new TakingGuideline(moment, 1, 1, 1, FqUnit.DAY, null).getDayMoment());
        }

        @ParameterizedTest(name = "instrucciones \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t\n"})
        @DisplayName("Las instrucciones son opcionales: null o en blanco se guardan como cadena vacía")
        void instructionsAreOptional(String instructions) throws IncorrectTakingGuidelinesException {
            TakingGuideline noInstructions = new TakingGuideline(dayMoment.DURINGLUNCH, 7, 1, 1, FqUnit.DAY, instructions);
            assertEquals("", noInstructions.getInstructions());
            assertFalse(noInstructions.hasInstructions());
        }

        @Test
        @DisplayName("Se eliminan los espacios sobrantes de las instrucciones")
        void instructionsAreStripped() throws IncorrectTakingGuidelinesException {
            TakingGuideline padded = new TakingGuideline(dayMoment.DURINGLUNCH, 7, 1, 1, FqUnit.DAY, "  En ayunas  ");
            assertEquals("En ayunas", padded.getInstructions());
        }

        @Test
        @DisplayName("Un momento del día null lanza IncorrectTakingGuidelinesException")
        void nullDayMomentThrows() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> new TakingGuideline(null, 30, 1, 24, FqUnit.HOUR, INSTRUCTIONS));
        }

        @ParameterizedTest(name = "duración {0}")
        @ValueSource(floats = {0f, -1f, -30f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY})
        @DisplayName("Una duración no positiva o no finita lanza IncorrectTakingGuidelinesException")
        void invalidDurationThrows(float duration) {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> new TakingGuideline(dayMoment.AFTERLUNCH, duration, 1, 24, FqUnit.HOUR, INSTRUCTIONS));
        }

        @Test
        @DisplayName("Una posología incorrecta lanza IncorrectTakingGuidelinesException")
        void invalidPosologyThrows() {
            assertAll(
                    () -> assertThrows(IncorrectTakingGuidelinesException.class,
                            () -> new TakingGuideline(dayMoment.AFTERLUNCH, 30, 0, 24, FqUnit.HOUR, null)),
                    () -> assertThrows(IncorrectTakingGuidelinesException.class,
                            () -> new TakingGuideline(dayMoment.AFTERLUNCH, 30, 1, -24, FqUnit.HOUR, null)),
                    () -> assertThrows(IncorrectTakingGuidelinesException.class,
                            () -> new TakingGuideline(dayMoment.AFTERLUNCH, 30, 1, 24, null, null)));
        }

        @Test
        @DisplayName("Una posología null lanza IncorrectTakingGuidelinesException")
        void nullPosologyThrows() {
            assertThrows(IncorrectTakingGuidelinesException.class,
                    () -> new TakingGuideline(dayMoment.AFTERLUNCH, 30, null, INSTRUCTIONS));
        }
    }

    @Nested
    @DisplayName("Setters")
    class Setters {

        @Test
        @DisplayName("setDayMoment modifica el momento del día")
        void setDayMoment() throws IncorrectTakingGuidelinesException {
            guideline.setDayMoment(dayMoment.BEFOREDINNER);
            assertEquals(dayMoment.BEFOREDINNER, guideline.getDayMoment());
        }

        @Test
        @DisplayName("setDayMoment(null) lanza excepción y conserva el valor anterior")
        void setNullDayMomentKeepsPreviousValue() {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> guideline.setDayMoment(null));
            assertEquals(dayMoment.AFTERBREAKFAST, guideline.getDayMoment());
        }

        @Test
        @DisplayName("setDuration modifica la duración")
        void setDuration() throws IncorrectTakingGuidelinesException {
            guideline.setDuration(90);
            assertEquals(90f, guideline.getDuration());
        }

        @ParameterizedTest(name = "duración {0}")
        @ValueSource(floats = {0f, -5f, Float.NaN})
        @DisplayName("setDuration con un valor inválido lanza excepción y conserva el valor anterior")
        void setInvalidDurationKeepsPreviousValue(float duration) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> guideline.setDuration(duration));
            assertEquals(30f, guideline.getDuration());
        }

        @Test
        @DisplayName("setPosology sustituye la posología")
        void setPosology() throws IncorrectTakingGuidelinesException {
            Posology newPosology = new Posology(2, 12, FqUnit.HOUR);
            guideline.setPosology(newPosology);
            assertSame(newPosology, guideline.getPosology());
        }

        @Test
        @DisplayName("setPosology(null) lanza excepción y conserva la posología anterior")
        void setNullPosologyKeepsPreviousValue() throws IncorrectTakingGuidelinesException {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> guideline.setPosology(null));
            assertEquals(new Posology(1, 24, FqUnit.HOUR), guideline.getPosology());
        }

        @Test
        @DisplayName("setInstructions modifica o elimina las instrucciones")
        void setInstructions() {
            guideline.setInstructions("Con comida");
            assertEquals("Con comida", guideline.getInstructions());
            guideline.setInstructions(null);
            assertFalse(guideline.hasInstructions());
        }

        @Test
        @DisplayName("modifyDose reemplaza sólo la dosis de la posología")
        void modifyDoseChangesOnlyTheDose() throws IncorrectTakingGuidelinesException {
            guideline.modifyDose(3);
            assertEquals(new Posology(3, 24, FqUnit.HOUR), guideline.getPosology());
            assertEquals(30f, guideline.getDuration());
        }

        @ParameterizedTest(name = "dosis {0}")
        @ValueSource(floats = {0f, -2f, Float.POSITIVE_INFINITY})
        @DisplayName("modifyDose con una dosis incorrecta lanza excepción y conserva la anterior")
        void modifyDoseWithIncorrectDoseKeepsPreviousDose(float dose) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> guideline.modifyDose(dose));
            assertEquals(1f, guideline.getPosology().getDose());
        }

        @Test
        @DisplayName("Los cambios en la posología obtenida se reflejan en la pauta")
        void posologyIsModifiableThroughGetter() throws IncorrectTakingGuidelinesException {
            guideline.getPosology().setFreq(12);
            assertEquals(12f, guideline.getPosology().getFreq());
        }
    }

    @Nested
    @DisplayName("Igualdad y representación")
    class Equality {

        @Test
        @DisplayName("Dos pautas con los mismos datos son iguales y comparten hashCode")
        void sameDataAreEqual() throws IncorrectTakingGuidelinesException {
            TakingGuideline same = new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, 1, 24, FqUnit.HOUR, INSTRUCTIONS);
            assertEquals(guideline, same);
            assertEquals(guideline.hashCode(), same.hashCode());
        }

        @Test
        @DisplayName("Pautas que difieren en algún dato no son iguales")
        void differentDataAreNotEqual() {
            assertAll(
                    () -> assertNotEquals(guideline,
                            new TakingGuideline(dayMoment.AFTERLUNCH, 30, 1, 24, FqUnit.HOUR, INSTRUCTIONS)),
                    () -> assertNotEquals(guideline,
                            new TakingGuideline(dayMoment.AFTERBREAKFAST, 31, 1, 24, FqUnit.HOUR, INSTRUCTIONS)),
                    () -> assertNotEquals(guideline,
                            new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, 2, 24, FqUnit.HOUR, INSTRUCTIONS)),
                    () -> assertNotEquals(guideline,
                            new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, 1, 24, FqUnit.HOUR, "Otras")));
        }

        @Test
        @DisplayName("equals es reflexivo")
        void equalsIsReflexive() {
            assertEquals(guideline, guideline);
        }

        @Test
        @DisplayName("Una pauta no es igual a null ni a un objeto de otro tipo")
        @SuppressWarnings("ConstantConditions")
        void notEqualToNullOrOtherType() {
            assertFalse(guideline.equals(null));
            assertFalse(guideline.equals(guideline.getPosology()));
        }

        @Test
        @DisplayName("toString muestra todos los datos de la pauta")
        void toStringShowsData() {
            String text = guideline.toString();
            assertTrue(text.contains("AFTERBREAKFAST") && text.contains("30.0") && text.contains(INSTRUCTIONS));
        }
    }
}
