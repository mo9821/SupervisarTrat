package doubles;

import data.HealthCardID;
import services.MedicalAppointmentsScheduling;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

/** Doble de la agenda: la red o el servicio fallan en cualquier operación. */
public class AgendaConnectionFailureDouble implements MedicalAppointmentsScheduling {

    private static final String MESSAGE = "Agenda de visitas no disponible";

    @Override
    public void getCurrentMedicalScheduling() throws ConnectException {
        throw new ConnectException(MESSAGE);
    }

    @Override
    public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip, String illness)
            throws ConnectException {
        throw new ConnectException(MESSAGE);
    }
}
