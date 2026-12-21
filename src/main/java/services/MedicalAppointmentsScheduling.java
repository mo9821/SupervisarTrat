package services;

import data.HealthCardID;
import services.exceptions.BadMedicalAppointmentException;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;

/**
 * Agenda de visitas y pruebas concertadas.
 */
public interface MedicalAppointmentsScheduling {

    /** Descarga y muestra las citas médicas de los próximos días. */
    void getCurrentMedicalScheduling() throws ConnectException;

    /** Registra oficialmente la próxima cita del paciente. */
    void setNextRevision(Date d, LocalTime h, int mShN, HealthCardID cip, String illness)
            throws ConnectException, BadMedicalAppointmentException;
}
