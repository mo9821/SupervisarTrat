package medicalconsultation;

import data.ProductID;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;

/**
 * Componente de {@link MedicalPrescription}: un medicamento prescrito junto con sus pautas de
 * administración y la cantidad de envases a adquirir en la farmacia.
 * <p>
 * El producto identifica la línea dentro de la prescripción, por lo que es inmutable.
 */
public class PrescriptionLine {

    private static final String QUANTITY = "la cantidad de envases";

    private final ProductID productID;
    private final TakingGuideline takingGuideline;
    private int quantity;

    public PrescriptionLine(ProductID prodID, TakingGuideline guideline, int qt)
            throws IncorrectParametersException {
        this.productID = ArgumentValidator.requireNonNull(prodID, "el producto");
        this.takingGuideline = ArgumentValidator.requireNonNull(guideline, "la pauta de administración");
        this.quantity = ArgumentValidator.requirePositive(qt, QUANTITY);
    }

    public ProductID getProductID() {
        return productID;
    }

    public TakingGuideline getTakingGuideline() {
        return takingGuideline;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) throws IncorrectParametersException {
        this.quantity = ArgumentValidator.requirePositive(quantity, QUANTITY);
    }

    /**
     * Reemplaza la dosis de la pauta de esta línea (Hide Delegate: el cliente no necesita
     * conocer la estructura interna pauta → posología).
     *
     * @throws IncorrectTakingGuidelinesException si la dosis no es un número positivo
     */
    public void modifyDose(float newDose) throws IncorrectTakingGuidelinesException {
        takingGuideline.modifyDose(newDose);
    }

    @Override
    public String toString() {
        return "PrescriptionLine{" + "product=" + productID.getProductCode() + ", quantity=" + quantity
                + ", guideline=" + takingGuideline + '}';
    }
}
