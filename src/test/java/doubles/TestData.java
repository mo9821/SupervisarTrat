package doubles;

import data.HealthCardID;
import data.ProductID;
import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;

/**
 * Datos de prueba compartidos por las clases de test y por los dobles.
 * <p>
 * Los constructores de las clases valor lanzan excepciones comprobadas; estos métodos de
 * fábrica las convierten en {@link IllegalArgumentException} porque un dato de prueba mal
 * escrito es un error del propio test, no una situación a probar.
 */
public final class TestData {

    public static final String ILLNESS = "Diabetes mellitus tipo 2";
    public static final String OTHER_ILLNESS = "Hipertensión arterial";
    public static final int FAMILY_DOCTOR = 280512;   // número de colegiado del médico de familia
    public static final int OTHER_DOCTOR = 280999;

    public static final HealthCardID CIP = healthCardID("BBBBBBBBQR648597");
    public static final HealthCardID OTHER_CIP = healthCardID("CCCCCCCCPS123456");

    public static final ProductID METFORMIN = productID("847000000011");
    public static final ProductID ATORVASTATIN = productID("847000000028");
    public static final ProductID SITAGLIPTIN = productID("847000000035");
    public static final ProductID UNKNOWN_PRODUCT = productID("847000000999");

    private TestData() {
    }

    public static HealthCardID healthCardID(String code) {
        try {
            return new HealthCardID(code);
        } catch (NullArgumentException | IncorrectFormatException e) {
            throw new IllegalArgumentException("Dato de prueba incorrecto: " + code, e);
        }
    }

    public static ProductID productID(String code) {
        try {
            return new ProductID(code);
        } catch (NullArgumentException | IncorrectFormatException e) {
            throw new IllegalArgumentException("Dato de prueba incorrecto: " + code, e);
        }
    }
}
