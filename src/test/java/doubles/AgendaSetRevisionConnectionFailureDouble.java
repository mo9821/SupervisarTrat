package doubles;

import data.HealthCardID;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

/** Doble de la agenda: se descarga correctamente, pero la conexión falla al registrar la cita. */
public class AgendaSetRevisionConnectionFailureDouble extends AgendaSuccessDouble {

    @Override
    public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip, String illness)
            throws ConnectException {
        throw new ConnectException("Conexión perdida con la agenda");
    }
}
