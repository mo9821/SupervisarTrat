package medicalconsultation;

/**
 * Unidad temporal de la frecuencia de las tomas de un medicamento.
 * <p>
 * Por ejemplo, «cada 24 horas» puede expresarse como frecuencia 24 y unidad {@link #HOUR},
 * o como frecuencia 1 y unidad {@link #DAY}.
 */
public enum FqUnit {
    HOUR, DAY, WEEK, MONTH
}
