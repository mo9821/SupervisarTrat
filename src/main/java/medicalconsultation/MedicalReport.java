package medicalconsultation;

import data.HealthCardID;
import medicalconsultation.exceptions.IncorrectParametersException;

import java.awt.Graphics;

/**
 * A class that represents a medical report: el informe de una prueba diagnóstica realizada al
 * paciente, con la valoración textual del técnico de laboratorio y, opcionalmente, información
 * gráfica y otras observaciones.
 * <p>
 * El CIP, el médico solicitante y la enfermedad son obligatorios e inmutables. El técnico y la
 * valoración de resultados se incorporan después; mientras falte alguno de los dos el informe
 * no está completo (véase {@link #isComplete()}).
 */
public class MedicalReport {

    private static final String TECHNICIAN = "el nombre del técnico";
    private static final String RESULTS = "la valoración de los resultados";

    private final HealthCardID cip;           // the healthcard ID of the patient
    private String nameTech;                  // the name of the technician who realizes the test
    private final int membShipNumb;           // the family doctor who asked for the diagnostic test
    private final String illness;             // illness associated
    private String resultsAssesm;             // laboratory technician's textual assessments
    private Graphics resultsGraphic;          // graphic information (optional)
    private String otherObserv;               // other proper observations

    public MedicalReport(HealthCardID cip, int mSHn, String ill) throws IncorrectParametersException {
        this.cip = ArgumentValidator.requireNonNull(cip, "el CIP del paciente");
        this.membShipNumb = ArgumentValidator.requirePositive(mSHn, "el número de colegiado del médico");
        this.illness = ArgumentValidator.requireText(ill, "la enfermedad");
        this.otherObserv = "";
    }

    /** Constructor de conveniencia para crear un informe ya completado (facilita los tests). */
    public MedicalReport(HealthCardID cip, int mSHn, String ill, String nameTech, String resultsAssesm)
            throws IncorrectParametersException {
        this(cip, mSHn, ill);
        this.nameTech = ArgumentValidator.requireText(nameTech, TECHNICIAN);
        this.resultsAssesm = ArgumentValidator.requireText(resultsAssesm, RESULTS);
    }

    /** @return {@code true} si el informe tiene técnico y valoración de resultados */
    public boolean isComplete() {
        return nameTech != null && resultsAssesm != null;
    }

    public HealthCardID getCip() {
        return cip;
    }

    /** @return el nombre del técnico, o {@code null} si todavía no se ha indicado */
    public String getNameTech() {
        return nameTech;
    }

    public int getMembShipNumb() {
        return membShipNumb;
    }

    public String getIllness() {
        return illness;
    }

    /** @return la valoración de los resultados, o {@code null} si todavía no se ha indicado */
    public String getResultsAssesm() {
        return resultsAssesm;
    }

    /** @return la información gráfica, o {@code null} si el informe no la incluye */
    public Graphics getResultsGraphic() {
        return resultsGraphic;
    }

    public boolean hasResultsGraphic() {
        return resultsGraphic != null;
    }

    public String getOtherObserv() {
        return otherObserv;
    }

    public void setNameTech(String nameTech) throws IncorrectParametersException {
        this.nameTech = ArgumentValidator.requireText(nameTech, TECHNICIAN);
    }

    public void setResultsAssesm(String resultsAssesm) throws IncorrectParametersException {
        this.resultsAssesm = ArgumentValidator.requireText(resultsAssesm, RESULTS);
    }

    /** @param resultsGraphic información gráfica opcional ({@code null} para eliminarla) */
    public void setResultsGraphic(Graphics resultsGraphic) {
        this.resultsGraphic = resultsGraphic;
    }

    /** @param otherObserv otras observaciones ({@code null} equivale a ninguna) */
    public void setOtherObserv(String otherObserv) {
        this.otherObserv = otherObserv == null ? "" : otherObserv;
    }

    @Override
    public String toString() {
        return "MedicalReport{" + "cip=" + cip.getPersonalID() + ", illness='" + illness + '\''
                + ", membShipNumb=" + membShipNumb + ", nameTech='" + nameTech + '\''
                + ", resultsAssesm='" + resultsAssesm + '\'' + ", resultsGraphic=" + (hasResultsGraphic() ? "sí" : "no")
                + ", otherObserv='" + otherObserv + '\'' + '}';
    }
}
