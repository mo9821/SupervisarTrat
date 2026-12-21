package doubles;

import data.HealthCardID;
import services.exceptions.BadMedicalAppointmentException;

import java.time.LocalTime;
import java.util.Date;

/** Doble de la agenda: el día y la hora solicitados no están disponibles. */
public class AgendaUnavailableDateDouble extends AgendaSuccessDouble {

    @Override
    public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip, String illness)
            throws BadMedicalAppointmentException {
        throw new BadMedicalAppointmentException("La agenda no tiene disponible la fecha solicitada");
    }
}
