package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;

import java.util.Objects;

/**
 * Represents the taking guidelines for a medicine: momento del día, duración del tratamiento
 * (número de días), posología y, opcionalmente, instrucciones específicas de administración.
 * <p>
 * Igual que {@link Posology}, valida todos sus datos en el constructor y en los setters.
 */
public class TakingGuideline {

    private static final String DAY_MOMENT = "el momento del día";
    private static final String DURATION = "la duración";
    private static final String POSOLOGY = "la posología";
    private static final String NO_INSTRUCTIONS = "";

    private dayMoment dMoment;
    private float duration;
    private Posology posology;
    private String instructions;

    /**
     * Constructor del enunciado: recibe los datos de la posología por separado.
     *
     * @param dM momento del día
     * @param du duración en días
     * @param d  dosis
     * @param f  frecuencia
     * @param fu unidad de frecuencia
     * @param i  instrucciones específicas (opcionales: {@code null} o en blanco si no hay)
     */
    public TakingGuideline(dayMoment dM, float du, float d, float f, FqUnit fu, String i)
            throws IncorrectTakingGuidelinesException {
        this(dM, du, new Posology(d, f, fu), i);
    }

    /**
     * Constructor con la posología agrupada (refactoring <em>Introduce Parameter Object</em> sobre la
     * lista de parámetros del constructor anterior, que arrastra el grupo de datos dosis-frecuencia-unidad).
     */
    public TakingGuideline(dayMoment dM, float du, Posology posology, String i)
            throws IncorrectTakingGuidelinesException {
        this.dMoment = GuidelineValidator.requirePresent(dM, DAY_MOMENT);
        this.duration = GuidelineValidator.requirePositive(du, DURATION);
        this.posology = GuidelineValidator.requirePresent(posology, POSOLOGY);
        this.instructions = normalize(i);
    }

    private static String normalize(String instructions) {
        return instructions == null || instructions.isBlank() ? NO_INSTRUCTIONS : instructions.strip();
    }

    public dayMoment getDayMoment() {
        return dMoment;
    }

    public float getDuration() {
        return duration;
    }

    public Posology getPosology() {
        return posology;
    }

    /** @return las instrucciones específicas, o una cadena vacía si no se indicaron */
    public String getInstructions() {
        return instructions;
    }

    public boolean hasInstructions() {
        return !instructions.isEmpty();
    }

    public void setDayMoment(dayMoment dMoment) throws IncorrectTakingGuidelinesException {
        this.dMoment = GuidelineValidator.requirePresent(dMoment, DAY_MOMENT);
    }

    public void setDuration(float duration) throws IncorrectTakingGuidelinesException {
        this.duration = GuidelineValidator.requirePositive(duration, DURATION);
    }

    public void setPosology(Posology posology) throws IncorrectTakingGuidelinesException {
        this.posology = GuidelineValidator.requirePresent(posology, POSOLOGY);
    }

    public void setInstructions(String instructions) {
        this.instructions = normalize(instructions);
    }

    /**
     * Reemplaza la dosis de la posología (Hide Delegate).
     *
     * @throws IncorrectTakingGuidelinesException si la dosis no es un número positivo
     */
    public void modifyDose(float newDose) throws IncorrectTakingGuidelinesException {
        posology.setDose(newDose);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TakingGuideline that = (TakingGuideline) o;
        return dMoment == that.dMoment
                && Float.compare(duration, that.duration) == 0
                && posology.equals(that.posology)
                && instructions.equals(that.instructions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dMoment, duration, posology, instructions);
    }

    @Override
    public String toString() {
        return "TakingGuideline{" + "dayMoment=" + dMoment + ", duration=" + duration + " días"
                + ", posology=" + posology + ", instructions='" + instructions + '\'' + '}';
    }
}
