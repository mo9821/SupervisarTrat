package doubles;

import data.HealthCardID;
import services.MedicalAppointmentsScheduling;
import services.exceptions.BadMedicalAppointmentException;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

/**
 * Doble de la agenda para el escenario de éxito: la agenda se descarga y acepta la cita.
 * Actúa como espía, registrando las descargas y la última cita solicitada.
 */
public class AgendaSuccessDouble implements MedicalAppointmentsScheduling {

    /** Datos de una cita tal y como los recibe la agenda. */
    public record AppointmentRequest(Date date, LocalTime hour, int doctor, HealthCardID cip, String illness) {
    }

    private int schedulingDownloads;
    private AppointmentRequest lastRequest;

    @Override
    public void getCurrentMedicalScheduling() throws ConnectException {
        schedulingDownloads++;
    }

    @Override
    public void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip, String illness)
            throws ConnectException, BadMedicalAppointmentException {
        lastRequest = new AppointmentRequest(d, h, mShN, cip, illness);
    }

    public int getSchedulingDownloads() {
        return schedulingDownloads;
    }

    /** @return la última cita recibida, o {@code null} si no se ha solicitado ninguna */
    public AppointmentRequest getLastRequest() {
        return lastRequest;
    }
}
