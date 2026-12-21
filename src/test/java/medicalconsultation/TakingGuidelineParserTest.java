package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static medicalconsultation.TakingGuidelineParser.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TakingGuidelineParser")
class TakingGuidelineParserTest {

    /** Pauta válida completa; cada llamada devuelve un array nuevo. */
    private static String[] validGuidelines() {
        return new String[]{"AFTERBREAKFAST", "30", "1", "24", "HOUR", "Tomar con agua"};
    }

    /** Copia de la pauta válida con el dato de la posición indicada reemplazado. */
    private static String[] replacing(int position, String value) {
        String[] guidelines = validGuidelines();
        guidelines[position] = value;
        return guidelines;
    }

    @Nested
    @DisplayName("Pautas correctas")
    class ValidGuidelines {

        @Test
        @DisplayName("Interpreta los seis datos de una pauta completa")
        void parsesCompleteGuideline() throws IncorrectTakingGuidelinesException {
            TakingGuideline expected = new TakingGuideline(dayMoment.AFTERBREAKFAST, 30, 1, 24, FqUnit.HOUR,
                    "Tomar con agua");
            assertEquals(expected, parse(validGuidelines()));
        }

        @Test
        @DisplayName("Con cinco datos la pauta no tiene instrucciones específicas")
        void instructionsAreOptional() throws IncorrectTakingGuidelinesException {
            String[] withoutInstructions = Arrays.copyOf(validGuidelines(), MANDATORY_ITEMS);
            assertFalse(parse(withoutInstructions).hasInstructions());
        }

        @Test
        @DisplayName("Unas instrucciones null equivalen a no tener instrucciones")
        void nullInstructions() throws IncorrectTakingGuidelinesException {
            assertFalse(parse(replacing(INSTRUCTIONS, null)).hasInstructions());
        }

        @Test
        @DisplayName("Ignora mayúsculas/minúsculas y espacios alrededor de los datos")
        void ignoresCaseAndSurroundingSpaces() throws IncorrectTakingGuidelinesException {
            String[] untidy = {" afterBreakfast ", " 30 ", " 1 ", " 24 ", " hour ", "  Tomar con agua  "};
            assertEquals(parse(validGuidelines()), parse(untidy));
        }

        @ParameterizedTest(name = "dosis \"{0}\" = {1}")
        @CsvSource(delimiter = ';', value = {"2;2", "0.5;0.5", "0,5;0.5", ".5;0.5", ",25;0.25", "12.75;12.75", "007;7"})
        @DisplayName("Admite números enteros y decimales con punto o coma")
        void parsesDecimalNumbers(String text, float expected) throws IncorrectTakingGuidelinesException {
            assertEquals(expected, parse(replacing(DOSE, text)).getPosology().getDose());
        }

        @ParameterizedTest(name = "momento {0}")
        @EnumSource(dayMoment.class)
        @DisplayName("Reconoce todos los momentos del día")
        void parsesEveryDayMoment(dayMoment moment) throws IncorrectTakingGuidelinesException {
            assertEquals(moment, parse(replacing(DAY_MOMENT, moment.name())).getDayMoment());
        }

        @ParameterizedTest(name = "unidad {0}")
        @EnumSource(FqUnit.class)
        @DisplayName("Reconoce todas las unidades de frecuencia")
        void parsesEveryFrequencyUnit(FqUnit unit) throws IncorrectTakingGuidelinesException {
            assertEquals(unit, parse(replacing(FREQUENCY_UNIT, unit.name())).getPosology().getFreqUnit());
        }

        @Test
        @DisplayName("No modifica el array recibido")
        void doesNotModifyTheInput() throws IncorrectTakingGuidelinesException {
            String[] guidelines = validGuidelines();
            parse(guidelines);
            assertArrayEquals(validGuidelines(), guidelines);
        }
    }

    @Nested
    @DisplayName("Pautas incompletas o mal formadas")
    class IncorrectGuidelines {

        @Test
        @DisplayName("Un array null lanza IncorrectTakingGuidelinesException")
        void nullArrayThrows() {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(null));
        }

        @ParameterizedTest(name = "{0} datos")
        @ValueSource(ints = {0, 1, 4, 7, 10})
        @DisplayName("Un número de datos distinto de 5 o 6 lanza IncorrectTakingGuidelinesException")
        void wrongNumberOfItemsThrows(int size) {
            String[] guidelines = Arrays.copyOf(validGuidelines(), size);
            Arrays.fill(guidelines, Math.min(size, MAX_ITEMS), size, "extra");
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(guidelines));
        }

        static Stream<Arguments> missingMandatoryItems() {
            return IntStream.range(0, MANDATORY_ITEMS).boxed()
                    .flatMap(position -> Stream.of(null, "", "   ").map(value -> Arguments.of(position, value)));
        }

        @ParameterizedTest(name = "posición {0} = \"{1}\"")
        @MethodSource("missingMandatoryItems")
        @DisplayName("Un dato obligatorio ausente o en blanco lanza IncorrectTakingGuidelinesException")
        void missingMandatoryItemThrows(int position, String value) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(replacing(position, value)));
        }

        @ParameterizedTest(name = "momento \"{0}\"")
        @ValueSource(strings = {"MIDNIGHT", "AFTER BREAKFAST", "BEFOEMEALS", "3"})
        @DisplayName("Un momento del día desconocido lanza IncorrectTakingGuidelinesException")
        void unknownDayMomentThrows(String moment) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(replacing(DAY_MOMENT, moment)));
        }

        @ParameterizedTest(name = "unidad \"{0}\"")
        @ValueSource(strings = {"YEAR", "HOURS", "H", "1"})
        @DisplayName("Una unidad de frecuencia desconocida lanza IncorrectTakingGuidelinesException")
        void unknownFrequencyUnitThrows(String unit) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(replacing(FREQUENCY_UNIT, unit)));
        }

        static Stream<Arguments> malformedNumbers() {
            Stream<String> values = Stream.of("treinta", "-1", "+1", "1e3", "0x10", "NaN", "Infinity",
                    "1.5.2", "1,5,2", "1 5", "1.", "½");
            return values.flatMap(value -> Stream.of(DURATION, DOSE, FREQUENCY)
                    .map(position -> Arguments.of(position, value)));
        }

        @ParameterizedTest(name = "posición {0} = \"{1}\"")
        @MethodSource("malformedNumbers")
        @DisplayName("Un número mal formado en duración, dosis o frecuencia lanza IncorrectTakingGuidelinesException")
        void malformedNumberThrows(int position, String value) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(replacing(position, value)));
        }

        static Stream<Arguments> nonPositiveOrOverflowingNumbers() {
            String overflow = "1" + "0".repeat(40);   // excede el rango de float: infinito
            return Stream.of("0", "0.0", ",0", overflow)
                    .flatMap(value -> Stream.of(DURATION, DOSE, FREQUENCY)
                            .map(position -> Arguments.of(position, value)));
        }

        @ParameterizedTest(name = "posición {0} = \"{1}\"")
        @MethodSource("nonPositiveOrOverflowingNumbers")
        @DisplayName("Un valor cero o fuera de rango lanza IncorrectTakingGuidelinesException")
        void nonPositiveOrOverflowingNumberThrows(int position, String value) {
            assertThrows(IncorrectTakingGuidelinesException.class, () -> parse(replacing(position, value)));
        }
    }
}
