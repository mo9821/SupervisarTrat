package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;

import java.util.stream.Stream;

@DisplayName("ProductID")
class ProductIDTest implements StringCodeContract<ProductID> {

    @Override
    public ProductID create(String code) throws NullArgumentException, IncorrectFormatException {
        return new ProductID(code);
    }

    @Override
    public String codeOf(ProductID value) {
        return value.getProductCode();
    }

    @Override
    public String validCode() {
        return "036000291452";
    }

    @Override
    public String otherValidCode() {
        return "012345678905";
    }

    @Override
    public Stream<String> validCodes() {
        return Stream.of("036000291452", "012345678905", "000000000000", "999999999999");
    }

    @Override
    public Stream<String> malformedCodes() {
        return Stream.of(
                "",                 // vacío
                "            ",     // 12 espacios
                "03600029145",      // 11 dígitos
                "0360002914521",    // 13 dígitos
                "03600029145A",     // letra
                "036000 91452",     // espacio intermedio
                "-36000291452",     // signo
                "٠٣٦٠٠٠٢٩١٤٥٢");    // dígitos no ASCII (arábigo-índicos)
    }
}
