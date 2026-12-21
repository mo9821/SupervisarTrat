package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import medicalconsultation.exceptions.ProductAlreadyInPrescriptionException;
import medicalconsultation.exceptions.ProductNotInPrescriptionException;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A class that represents a medical prescription: la prescripción de un paciente para una
 * enfermedad, formada por un conjunto de líneas de prescripción (una por medicamento).
 * <p>
 * Las líneas se guardan en un {@link LinkedHashMap} indexado por {@link ProductID}:
 * <ul>
 *     <li>búsqueda en tiempo constante en las operaciones de modificación y eliminación;</li>
 *     <li>detección inmediata de productos duplicados (un producto, una línea);</li>
 *     <li>orden de inserción estable al mostrar o imprimir la prescripción.</li>
 * </ul>
 * Como agregado de sus líneas, es la Creadora (GRASP) de {@link PrescriptionLine}; la
 * interpretación de los datos de la pauta se delega en {@link TakingGuidelineParser}.
 */
public class MedicalPrescription {

    private final HealthCardID cip;        // the healthcard ID of the patient
    private final int membShipNumb;        // the membership number of the family doctor
    private final String illness;          // illness associated
    private ePrescripCode prescCode;       // the prescription code
    private Date prescDate;                // the current date
    private Date endDate;                  // the ending date for the new treatment
    private DigitalSignature eSign;        // the eSignature of the doctor
    private final Map<ProductID, PrescriptionLine> prescriptionLines;

    public MedicalPrescription(HealthCardID cip, int mSHn, String ill) throws IncorrectParametersException {
        this.cip = ArgumentValidator.requireNonNull(cip, "el CIP del paciente");
        this.membShipNumb = ArgumentValidator.requirePositive(mSHn, "el número de colegiado");
        this.illness = ArgumentValidator.requireText(ill, "la enfermedad");
        this.prescriptionLines = new LinkedHashMap<>();
    }

    /**
     * Añade una línea de prescripción.
     *
     * @param prodID   código del producto
     * @param instruct datos de la pauta, en este orden: momento del día, duración (días), dosis,
     *                 frecuencia, unidad de frecuencia y, opcionalmente, instrucciones específicas
     * @param qt       número de envases a adquirir en la farmacia
     * @throws ProductAlreadyInPrescriptionException si el producto ya está en la prescripción
     * @throws IncorrectTakingGuidelinesException    si la pauta o la posología son incorrectas o incompletas
     * @throws IncorrectParametersException          si el producto es {@code null} o la cantidad no es positiva
     */
    public void addLine(ProductID prodID, String[] instruct, int qt)
            throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException,
            IncorrectParametersException {
        ArgumentValidator.requireNonNull(prodID, "el producto");
        if (prescriptionLines.containsKey(prodID)) {
            throw new ProductAlreadyInPrescriptionException(
                    "El producto " + prodID.getProductCode() + " ya está en la prescripción");
        }
        TakingGuideline guideline = TakingGuidelineParser.parse(instruct);
        prescriptionLines.put(prodID, new PrescriptionLine(prodID, guideline, qt));
    }

    /**
     * Reemplaza la dosis de la línea del producto indicado.
     *
     * @throws ProductNotInPrescriptionException  si el producto no está en la prescripción
     * @throws IncorrectTakingGuidelinesException si la nueva dosis no es un número positivo
     */
    public void modifyDoseInLine(ProductID prodID, float newDose)
            throws ProductNotInPrescriptionException, IncorrectTakingGuidelinesException {
        findLine(prodID).getTakingGuideline().getPosology().setDose(newDose);
    }

    /**
     * Elimina la línea del producto indicado.
     *
     * @throws ProductNotInPrescriptionException si el producto no está en la prescripción
     */
    public void removeLine(ProductID prodID) throws ProductNotInPrescriptionException {
        if (prescriptionLines.remove(prodID) == null) {
            throw notInPrescription(prodID);
        }
    }

    /** @return la línea del producto indicado */
    public PrescriptionLine getPrescriptionLine(ProductID prodID) throws ProductNotInPrescriptionException {
        return findLine(prodID);
    }

    public boolean containsProduct(ProductID prodID) {
        return prescriptionLines.containsKey(prodID);
    }

    /** @return copia no modificable de las líneas, en orden de inserción */
    public List<PrescriptionLine> getPrescriptionLines() {
        return List.copyOf(prescriptionLines.values());
    }

    private PrescriptionLine findLine(ProductID prodID) throws ProductNotInPrescriptionException {
        PrescriptionLine line = prescriptionLines.get(prodID);
        if (line == null) {
            throw notInPrescription(prodID);
        }
        return line;
    }

    private static ProductNotInPrescriptionException notInPrescription(ProductID prodID) {
        String code = prodID == null ? "null" : prodID.getProductCode();
        return new ProductNotInPrescriptionException("El producto " + code + " no forma parte de la prescripción");
    }

    // --- Getters y setters ---

    public HealthCardID getCip() {
        return cip;
    }

    public int getMembShipNumb() {
        return membShipNumb;
    }

    public String getIllness() {
        return illness;
    }

    public ePrescripCode getPrescCode() {
        return prescCode;
    }

    public void setPrescCode(ePrescripCode prescCode) {
        this.prescCode = prescCode;
    }

    /** @return copia de la fecha de prescripción ({@code null} si no se ha establecido) */
    public Date getPrescDate() {
        return copyOf(prescDate);
    }

    public void setPrescDate(Date prescDate) {
        this.prescDate = copyOf(prescDate);
    }

    /** @return copia de la fecha de finalización del tratamiento ({@code null} si no se ha establecido) */
    public Date getEndDate() {
        return copyOf(endDate);
    }

    public void setEndDate(Date endDate) {
        this.endDate = copyOf(endDate);
    }

    public DigitalSignature getESign() {
        return eSign;
    }

    public void setESign(DigitalSignature eSign) {
        this.eSign = eSign;
    }

    /** {@link Date} es mutable: se guardan y devuelven copias defensivas. */
    private static Date copyOf(Date date) {
        return date == null ? null : new Date(date.getTime());
    }

    @Override
    public String toString() {
        return "MedicalPrescription{" + "cip=" + cip.getPersonalID() + ", membShipNumb=" + membShipNumb
                + ", illness='" + illness + '\'' + ", prescCode=" + prescCode + ", prescDate=" + prescDate
                + ", endDate=" + endDate + ", signed=" + (eSign != null) + ", lines=" + prescriptionLines.values()
                + '}';
    }
}
