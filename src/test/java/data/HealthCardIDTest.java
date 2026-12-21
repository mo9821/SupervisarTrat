package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HealthCardID")
class HealthCardIDTest {

    private static final String VALID_CODE = "BBBBBBBBQR648597";

    @Test
    @DisplayName("Un CIP de 16 caracteres alfanuméricos es válido")
    void validCodeIsAccepted() throws Exception {
        assertEquals(VALID_CODE, new HealthCardID(VALID_CODE).getPersonalID());
    }

    @Test
    @DisplayName("Un CIP null lanza NullArgumentException")
    void nullCodeThrowsNullArgumentException() {
        assertThrows(NullArgumentException.class, () -> new HealthCardID(null));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @ValueSource(strings = {"", "   ", "BBBBBBBBQR64859", "BBBBBBBBQR6485970", "BBBBBBBB-R648597", "BBBBBBBB R648597"})
    @DisplayName("Un CIP mal formado lanza IncorrectFormatException")
    void malformedCodeThrowsIncorrectFormatException(String code) {
        assertThrows(IncorrectFormatException.class, () -> new HealthCardID(code));
    }

    @Test
    @DisplayName("Dos CIP con el mismo código son iguales y tienen el mismo hashCode")
    void equalCodesAreEqual() throws Exception {
        HealthCardID a = new HealthCardID(VALID_CODE);
        HealthCardID b = new HealthCardID(VALID_CODE);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    @DisplayName("Dos CIP con distinto código no son iguales")
    void differentCodesAreNotEqual() throws Exception {
        assertNotEquals(new HealthCardID(VALID_CODE), new HealthCardID("1234567890ABCDEF"));
    }
}
