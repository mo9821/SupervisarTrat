package data;

import data.exceptions.IncorrectFormatException;
import data.exceptions.NullArgumentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Interfaz de test para las clases valor que encapsulan un código {@code String} con un formato
 * concreto ({@link HealthCardID}, {@link ProductID} y {@link ePrescripCode}).
 * <p>
 * Comprueba las dos situaciones excepcionales del enunciado (valor {@code null} y código mal
 * formado) y que los códigos válidos se guardan sin alteraciones. Las clases de test concretas
 * sólo indican cómo construir el objeto y qué ejemplos son válidos o inválidos.
 * <p>
 * El ciclo de vida {@code PER_CLASS} permite que los proveedores de {@code @MethodSource} sean
 * métodos de instancia abstractos, de modo que el compilador obliga a implementarlos.
 *
 * @param <T> clase valor bajo prueba
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
interface StringCodeContract<T> extends ValueObjectContract<T> {

    /** Construye la clase valor bajo prueba a partir de un código. */
    T create(String code) throws NullArgumentException, IncorrectFormatException;

    /** Devuelve el código encapsulado por la instancia. */
    String codeOf(T value);

    /** Código válido de referencia. */
    String validCode();

    /** Código válido distinto del de referencia. */
    String otherValidCode();

    /** Ejemplos de códigos válidos (incluidos los casos límite). */
    Stream<String> validCodes();

    /** Ejemplos de códigos mal formados. */
    Stream<String> malformedCodes();

    @Override
    default T createValue() throws Exception {
        return create(validCode());
    }

    @Override
    default T createDifferentValue() throws Exception {
        return create(otherValidCode());
    }

    @Test
    @DisplayName("Un código null lanza NullArgumentException")
    default void nullCodeThrowsNullArgumentException() {
        assertThrows(NullArgumentException.class, () -> create(null));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("malformedCodes")
    @DisplayName("Un código mal formado lanza IncorrectFormatException")
    default void malformedCodeThrowsIncorrectFormatException(String code) {
        assertThrows(IncorrectFormatException.class, () -> create(code));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("validCodes")
    @DisplayName("Un código válido se acepta y se guarda sin alteraciones")
    default void validCodeIsStoredUnchanged(String code) throws Exception {
        assertEquals(code, codeOf(create(code)));
    }

    @Test
    @DisplayName("toString muestra el código")
    default void toStringShowsTheCode() throws Exception {
        assertTrue(createValue().toString().contains(validCode()));
    }
}
