package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;

import java.util.stream.Stream;

@DisplayName("ePrescripCode")
class ePrescripCodeTest implements StringCodeContract<ePrescripCode> {

    @Override
    public ePrescripCode create(String code) throws NullArgumentException, IncorrectFormatException {
        return new ePrescripCode(code);
    }

    @Override
    public String codeOf(ePrescripCode value) {
        return value.getCode();
    }

    @Override
    public String validCode() {
        return "CT0000012345";
    }

    @Override
    public String otherValidCode() {
        return "MD9876543210";
    }

    @Override
    public Stream<String> validCodes() {
        return Stream.of("CT0000012345", "MD9876543210", "AA0000000000", "ZZ9999999999");
    }

    @Override
    public Stream<String> malformedCodes() {
        return Stream.of(
                "",                 // vacío
                "            ",     // 12 espacios
                "ct0000012345",     // letras en minúscula
                "C00000012345",     // una sola letra
                "CTA000012345",     // tres letras
                "CT000001234",      // 9 dígitos
                "CT00000123456",    // 11 dígitos
                "CT 000012345",     // espacio intermedio
                "0000012345CT",     // orden invertido
                "ÇT0000012345");    // letra fuera del alfabeto ASCII
    }
}
