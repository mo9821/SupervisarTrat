package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DigitalSignature")
class DigitalSignatureTest implements ValueObjectContract<DigitalSignature> {

    private static final byte[] SIGNATURE_BYTES = {0x0A, 0x1B, 0x2C, 0x3D};

    @Override
    public DigitalSignature createValue() throws Exception {
        return new DigitalSignature(SIGNATURE_BYTES.clone());
    }

    @Override
    public DigitalSignature createDifferentValue() throws Exception {
        return new DigitalSignature(new byte[]{0x0A, 0x1B, 0x2C, 0x3E});
    }

    @Test
    @DisplayName("Una firma null lanza NullArgumentException")
    void nullSignatureThrowsNullArgumentException() {
        assertThrows(NullArgumentException.class, () -> new DigitalSignature(null));
    }

    @Test
    @DisplayName("Una firma vacía lanza IncorrectFormatException")
    void emptySignatureThrowsIncorrectFormatException() {
        assertThrows(IncorrectFormatException.class, () -> new DigitalSignature(new byte[0]));
    }

    @Test
    @DisplayName("Una firma de un solo byte es válida (caso límite)")
    void singleByteSignatureIsValid() throws Exception {
        assertArrayEquals(new byte[]{0x01}, new DigitalSignature(new byte[]{0x01}).getSignature());
    }

    @Test
    @DisplayName("getSignature devuelve el contenido de la firma")
    void getSignatureReturnsTheBytes() throws Exception {
        assertArrayEquals(SIGNATURE_BYTES, createValue().getSignature());
    }

    @Test
    @DisplayName("Modificar el array original no altera la firma (copia defensiva en el constructor)")
    void constructorMakesDefensiveCopy() throws Exception {
        byte[] original = SIGNATURE_BYTES.clone();
        DigitalSignature signature = new DigitalSignature(original);
        original[0] = 0x7F;
        assertArrayEquals(SIGNATURE_BYTES, signature.getSignature());
    }

    @Test
    @DisplayName("Modificar el array devuelto no altera la firma (copia defensiva en el getter)")
    void getterReturnsDefensiveCopy() throws Exception {
        DigitalSignature signature = createValue();
        byte[] returned = signature.getSignature();
        returned[0] = 0x7F;
        assertArrayEquals(SIGNATURE_BYTES, signature.getSignature());
        assertNotSame(signature.getSignature(), signature.getSignature());
    }

    @Test
    @DisplayName("toString no revela el contenido de la firma, sólo su longitud")
    void toStringOnlyShowsLength() throws Exception {
        assertEquals("DigitalSignature{length=4 bytes}", createValue().toString());
    }
}
