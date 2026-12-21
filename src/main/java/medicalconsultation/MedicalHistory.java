package medicalconsultation;

import data.HealthCardID;
import medicalconsultation.exceptions.IncorrectParametersException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A class that represents a medical history (Historia Clínica Electrónica, HCE).
 * <p>
 * Además de las anotaciones del enunciado, la HCE contiene los informes de las pruebas
 * diagnósticas realizadas al paciente, en orden cronológico. Por el patrón Experto en
 * Información, es la propia HCE quien sabe cuál es el informe de la última prueba
 * ({@link #getLastMedicalReport()}).
 */
public class MedicalHistory {

    /** Separador entre anotaciones sucesivas de la historia clínica. */
    public static final String ANNOTATION_SEPARATOR = "\n";

    private final HealthCardID cip;                   // the CIP of the patient
    private int membShipNumb;                         // the membership number of the family doctor
    private String history;                           // the diverse annotations in the patient's HCE
    private final List<MedicalReport> medicalReports; // diagnostic test reports, oldest first

    public MedicalHistory(HealthCardID cip, int memberShipNum) throws IncorrectParametersException {
        this.cip = ArgumentValidator.requireNonNull(cip, "el CIP del paciente");
        this.membShipNumb = ArgumentValidator.requirePositive(memberShipNum, "el número de colegiado");
        this.history = "";
        this.medicalReports = new ArrayList<>();
    }

    /**
     * Adds new annotations to the patient history, después de las ya existentes.
     *
     * @throws IncorrectParametersException si la anotación es {@code null} o está en blanco
     */
    public void addMedicalHistoryAnnotations(String annot) throws IncorrectParametersException {
        ArgumentValidator.requireText(annot, "la anotación");
        history = history.isEmpty() ? annot : history + ANNOTATION_SEPARATOR + annot;
    }

    /**
     * Modifies the family doctor for patient.
     *
     * @throws IncorrectParametersException si el número de colegiado no es positivo
     */
    public void setNewDoctor(int mshN) throws IncorrectParametersException {
        this.membShipNumb = ArgumentValidator.requirePositive(mshN, "el número de colegiado");
    }

    /**
     * Incorpora el informe de una prueba diagnóstica, que pasa a ser el más reciente.
     *
     * @throws IncorrectParametersException si el informe es {@code null} o pertenece a otro paciente
     */
    public void addMedicalReport(MedicalReport report) throws IncorrectParametersException {
        ArgumentValidator.requireNonNull(report, "el informe médico");
        if (!cip.equals(report.getCip())) {
            throw new IncorrectParametersException("El informe médico pertenece a otro paciente ("
                    + report.getCip().getPersonalID() + ")");
        }
        medicalReports.add(report);
    }

    /** @return el informe de la última prueba diagnóstica, si existe alguno */
    public Optional<MedicalReport> getLastMedicalReport() {
        return medicalReports.isEmpty() ? Optional.empty() : Optional.of(medicalReports.getLast());
    }

    /** @return copia no modificable de los informes de la HCE, del más antiguo al más reciente */
    public List<MedicalReport> getMedicalReports() {
        return List.copyOf(medicalReports);
    }

    public HealthCardID getCip() {
        return cip;
    }

    public int getMembShipNumb() {
        return membShipNumb;
    }

    public String getHistory() {
        return history;
    }

    @Override
    public String toString() {
        return "MedicalHistory{" + "cip=" + cip.getPersonalID() + ", membShipNumb=" + membShipNumb
                + ", reports=" + medicalReports.size() + ", history='" + history + '\'' + '}';
    }
}
