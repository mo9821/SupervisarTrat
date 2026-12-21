package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Interpreta los datos de una pauta de administración introducidos por el médico
 * ({@code String[] instruct}) y construye el {@link TakingGuideline} correspondiente.
 * <p>
 * Fabricación Pura (GRASP): la conversión de texto a objetos del dominio no es
 * responsabilidad natural de {@link MedicalPrescription}, que antes la incluía
 * (smell <em>Large Class</em> / violación de SRP, refactoring <em>Extract Class</em>).
 * <p>
 * Formato del array, en orden: momento del día, duración (días), dosis, frecuencia,
 * unidad de frecuencia y, opcionalmente, instrucciones específicas. Los enumerados no
 * distinguen mayúsculas y los números admiten punto o coma decimal ({@code "0,5"}).
 */
final class TakingGuidelineParser {

    // Posición de cada dato en el array (mismo orden que el constructor de TakingGuideline)
    static final int DAY_MOMENT = 0;
    static final int DURATION = 1;
    static final int DOSE = 2;
    static final int FREQUENCY = 3;
    static final int FREQUENCY_UNIT = 4;
    static final int INSTRUCTIONS = 5;

    static final int MANDATORY_ITEMS = 5;
    static final int MAX_ITEMS = 6;

    /** Número decimal sin signo ni exponente: "12", "0.5", "0,5", ".5". */
    private static final Pattern NUMBER = Pattern.compile("\\d+([.,]\\d+)?|[.,]\\d+");

    private TakingGuidelineParser() {
        // Clase de utilidad: no instanciable
    }

    /**
     * @param instruct datos de la pauta introducidos por el médico
     * @return la pauta de administración correspondiente, ya validada
     * @throws IncorrectTakingGuidelinesException si faltan datos, sobran datos o alguno es incorrecto
     */
    static TakingGuideline parse(String[] instruct) throws IncorrectTakingGuidelinesException {
        if (instruct == null) {
            throw new IncorrectTakingGuidelinesException("Pauta incompleta: no se ha indicado ningún dato");
        }
        if (instruct.length < MANDATORY_ITEMS || instruct.length > MAX_ITEMS) {
            throw new IncorrectTakingGuidelinesException("Se esperan " + MANDATORY_ITEMS + " o " + MAX_ITEMS
                    + " datos en la pauta y se han recibido " + instruct.length);
        }
        dayMoment moment = parseEnum(dayMoment.class, item(instruct, DAY_MOMENT, "el momento del día"));
        float duration = parseNumber(item(instruct, DURATION, "la duración"));
        float dose = parseNumber(item(instruct, DOSE, "la dosis"));
        float frequency = parseNumber(item(instruct, FREQUENCY, "la frecuencia"));
        FqUnit unit = parseEnum(FqUnit.class, item(instruct, FREQUENCY_UNIT, "la unidad de frecuencia"));
        String instructions = instruct.length > INSTRUCTIONS ? instruct[INSTRUCTIONS] : null;
        return new TakingGuideline(moment, duration, dose, frequency, unit, instructions);
    }

    private static String item(String[] instruct, int position, String description)
            throws IncorrectTakingGuidelinesException {
        String value = instruct[position];
        if (value == null || value.isBlank()) {
            throw new IncorrectTakingGuidelinesException("Pauta incompleta: falta " + description);
        }
        return value.strip();
    }

    private static float parseNumber(String value) throws IncorrectTakingGuidelinesException {
        if (!NUMBER.matcher(value).matches()) {
            throw new IncorrectTakingGuidelinesException("Valor numérico incorrecto en la pauta: '" + value + "'");
        }
        return Float.parseFloat(value.replace(',', '.'));
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String value)
            throws IncorrectTakingGuidelinesException {
        try {
            return Enum.valueOf(type, value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IncorrectTakingGuidelinesException(
                    "Valor desconocido para " + type.getSimpleName() + ": '" + value + "'");
        }
    }
}
