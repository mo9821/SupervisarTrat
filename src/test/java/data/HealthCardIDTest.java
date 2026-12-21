package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;

import java.util.stream.Stream;

@DisplayName("HealthCardID")
class HealthCardIDTest implements StringCodeContract<HealthCardID> {

    @Override
    public HealthCardID create(String code) throws NullArgumentException, IncorrectFormatException {
        return new HealthCardID(code);
    }

    @Override
    public String codeOf(HealthCardID value) {
        return value.getPersonalID();
    }

    @Override
    public String validCode() {
        return "BBBBBBBBQR648597";
    }

    @Override
    public String otherValidCode() {
        return "1234567890ABCDEF";
    }

    @Override
    public Stream<String> validCodes() {
        return Stream.of("BBBBBBBBQR648597", "1234567890ABCDEF", "abcdefghijklmnop", "0000000000000000");
    }

    @Override
    public Stream<String> malformedCodes() {
        return Stream.of(
                "",                      // vacío
                "                ",      // 16 espacios
                "BBBBBBBBQR64859",       // 15 caracteres
                "BBBBBBBBQR6485970",     // 17 caracteres
                "BBBBBBBB-R648597",      // carácter no alfanumérico
                "BBBBBBBB R648597",      // espacio intermedio
                " BBBBBBBBQR64859",      // espacio inicial
                "BBBBBBBBQR64859Ñ");     // letra fuera del alfabeto ASCII
    }
}
