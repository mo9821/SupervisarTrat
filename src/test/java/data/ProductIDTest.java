package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProductID")
class ProductIDTest {

    private static final String VALID_CODE = "036000291452";

    @Test
    @DisplayName("Un UPC de 12 dígitos es válido")
    void validCodeIsAccepted() throws Exception {
        assertEquals(VALID_CODE, new ProductID(VALID_CODE).getProductCode());
    }

    @Test
    @DisplayName("Un UPC null lanza NullArgumentException")
    void nullCodeThrowsNullArgumentException() {
        assertThrows(NullArgumentException.class, () -> new ProductID(null));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = {"", "   ", "03600029145", "0360002914521", "03600029145A", "036000 91452"})
    @DisplayName("Un UPC mal formado lanza IncorrectFormatException")
    void malformedCodeThrowsIncorrectFormatException(String code) {
        assertThrows(IncorrectFormatException.class, () -> new ProductID(code));
    }

    @Test
    @DisplayName("Dos UPC con el mismo código son iguales y tienen el mismo hashCode")
    void equalCodesAreEqual() throws Exception {
        ProductID a = new ProductID(VALID_CODE);
        ProductID b = new ProductID(VALID_CODE);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    @DisplayName("Dos UPC con distinto código no son iguales")
    void differentCodesAreNotEqual() throws Exception {
        assertNotEquals(new ProductID(VALID_CODE), new ProductID("012345678905"));
    }
}
