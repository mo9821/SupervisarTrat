package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

import java.util.regex.Pattern;

/**
 * Identificador de un medicamento: código UPC (Universal Product Code).
 * <p>
 * Formato escogido: UPC-A, es decir, exactamente 12 dígitos decimales. Clase valor inmutable.
 */
public final class ProductID {

    private static final Pattern FORMAT = Pattern.compile("[0-9]{12}");

    private final String productCode;

    public ProductID(String code) throws NullArgumentException, IncorrectFormatException {
        this.productCode = DataValidator.requireCode(code, FORMAT, ProductID.class, "12 dígitos (UPC-A)");
    }

    public String getProductCode() {
        return productCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductID productID = (ProductID) o;
        return productCode.equals(productID.productCode);
    }

    @Override
    public int hashCode() {
        return productCode.hashCode();
    }

    @Override
    public String toString() {
        return "ProductID{" + "UPC code='" + productCode + '\'' + '}';
    }
}
