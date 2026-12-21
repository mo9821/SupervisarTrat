package medicalconsultation;

import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;

import java.util.Objects;

/**
 * Package for the classes involved in the use case Supervise treatment.
 * <p>
 * A class that represents the posology of a medicine: dosis (unidades del medicamento por toma)
 * y frecuencia de las tomas, expresada como un número y una unidad temporal.
 * <p>
 * Todos los valores se validan tanto en el constructor como en los setters, de modo que una
 * posología nunca puede quedar en un estado inválido.
 */
public class Posology {

    private static final String DOSE = "la dosis";
    private static final String FREQUENCY = "la frecuencia";
    private static final String FREQUENCY_UNIT = "la unidad de frecuencia";

    private float dose;
    private float freq;
    private FqUnit freqUnit;

    public Posology(float d, float f, FqUnit u) throws IncorrectTakingGuidelinesException {
        this.dose = GuidelineValidator.requirePositive(d, DOSE);
        this.freq = GuidelineValidator.requirePositive(f, FREQUENCY);
        this.freqUnit = GuidelineValidator.requirePresent(u, FREQUENCY_UNIT);
    }

    public float getDose() {
        return dose;
    }

    public float getFreq() {
        return freq;
    }

    public FqUnit getFreqUnit() {
        return freqUnit;
    }

    public void setDose(float dose) throws IncorrectTakingGuidelinesException {
        this.dose = GuidelineValidator.requirePositive(dose, DOSE);
    }

    public void setFreq(float freq) throws IncorrectTakingGuidelinesException {
        this.freq = GuidelineValidator.requirePositive(freq, FREQUENCY);
    }

    public void setFreqUnit(FqUnit freqUnit) throws IncorrectTakingGuidelinesException {
        this.freqUnit = GuidelineValidator.requirePresent(freqUnit, FREQUENCY_UNIT);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Posology that = (Posology) o;
        return Float.compare(dose, that.dose) == 0
                && Float.compare(freq, that.freq) == 0
                && freqUnit == that.freqUnit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(dose, freq, freqUnit);
    }

    @Override
    public String toString() {
        return "Posology{" + "dose=" + dose + ", freq=" + freq + ", freqUnit=" + freqUnit + '}';
    }
}
