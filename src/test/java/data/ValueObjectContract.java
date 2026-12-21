package data;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Interfaz de test con métodos default que comprueba el contrato común de las clases valor
 * del paquete {@code data}: inmutabilidad e igualdad por valor ({@code equals}/{@code hashCode}).
 * <p>
 * Cada clase de test sólo aporta dos ejemplos (un valor de referencia y otro distinto) y hereda
 * todos estos casos de prueba, evitando duplicarlos en cada test.
 *
 * @param <T> clase valor bajo prueba
 */
interface ValueObjectContract<T> {

    /** Crea una instancia nueva con el valor de referencia (cada llamada devuelve otro objeto). */
    T createValue() throws Exception;

    /** Crea una instancia con un valor distinto del de referencia. */
    T createDifferentValue() throws Exception;

    @Test
    @DisplayName("La clase es final y todos sus atributos son private final (inmutable)")
    default void classIsImmutable() throws Exception {
        Class<?> type = createValue().getClass();
        assertTrue(Modifier.isFinal(type.getModifiers()), "la clase debe ser final");
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            int modifiers = field.getModifiers();
            assertTrue(Modifier.isPrivate(modifiers) && Modifier.isFinal(modifiers),
                    "el atributo " + field.getName() + " debe ser private final");
        }
    }

    @Test
    @DisplayName("equals es reflexivo")
    default void equalsIsReflexive() throws Exception {
        T value = createValue();
        assertEquals(value, value);
    }

    @Test
    @DisplayName("Dos instancias con el mismo valor son iguales (simetría) y comparten hashCode")
    default void sameValueImpliesEqualsAndSameHashCode() throws Exception {
        T first = createValue();
        T second = createValue();
        assertNotSame(first, second);
        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("Dos instancias con distinto valor no son iguales")
    default void differentValuesAreNotEqual() throws Exception {
        T value = createValue();
        T other = createDifferentValue();
        assertNotEquals(value, other);
        assertNotEquals(other, value);
    }

    @Test
    @DisplayName("Una instancia nunca es igual a null")
    @SuppressWarnings("ConstantConditions")
    default void isNotEqualToNull() throws Exception {
        assertFalse(createValue().equals(null));
    }

    @Test
    @DisplayName("Una instancia no es igual a un objeto de otro tipo")
    default void isNotEqualToObjectOfAnotherType() throws Exception {
        T value = createValue();
        assertFalse(value.equals(value.toString()));
        assertFalse(value.equals(new Object()));
    }

    @Test
    @DisplayName("toString identifica la clase")
    default void toStringNamesTheClass() throws Exception {
        T value = createValue();
        assertTrue(value.toString().startsWith(value.getClass().getSimpleName()));
    }
}
