package medicalconsultation;

/**
 * Momento del día en que debe administrarse un medicamento.
 * <p>
 * El nombre del enumerado se mantiene en minúscula por fidelidad al enunciado. Se ha corregido
 * la errata {@code BEFOEMEALS} del enunciado por {@link #BEFOREMEALS} (refactoring Rename).
 */
public enum dayMoment {
    BEFOREBREAKFAST, DURINGBREAKFAST, AFTERBREAKFAST,
    BEFORELUNCH, DURINGLUNCH, AFTERLUNCH,
    BEFOREDINNER, DURINGDINNER, AFTERDINNER,
    BEFOREMEALS, DURINGMEALS, AFTERMEALS
}
