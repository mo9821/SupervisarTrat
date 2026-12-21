package medicalconsultation;

import data.HealthCardID;
import doubles.AgendaConnectionFailureDouble;
import doubles.AgendaSetRevisionConnectionFailureDouble;
import doubles.AgendaSuccessDouble;
import doubles.AgendaSuccessDouble.AppointmentRequest;
import doubles.AgendaUnavailableDateDouble;
import medicalconsultation.exceptions.ProceduralException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import services.exceptions.BadMedicalAppointmentException;

import java.net.ConnectException;
import java.time.LocalTime;
import java.util.Date;
import java.util.stream.Stream;

import static doubles.TestData.*;
import static medicalconsultation.UseCaseStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pasos 22-29 del DSS: agenda de visitas, programación de la próxima revisión y fin de la revisión. */
@DisplayName("ConsultationTerminal · próxima revisión y fin (pasos 22-29)")
class ConsultationTerminalSchedulingTest extends ConsultationTerminalTestBase {

    private static final AppointmentRequest EXPECTED_APPOINTMENT =
            new AppointmentRequest(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);

    @Nested
    @DisplayName("accessMedicalScheduling")
    class AccessMedicalScheduling {

        @Test
        @DisplayName("Descarga la agenda de visitas concertadas")
        void downloadsTheAgenda() throws Exception {
            advanceTo(PRESCRIPTION_SENT);
            terminal.accessMedicalScheduling();
            assertEquals(1, agenda.getSchedulingDownloads());
        }

        @Test
        @DisplayName("Puede consultarse de nuevo antes de programar la revisión")
        void canBeRepeated() throws Exception {
            advanceTo(SCHEDULING_ACCESSED);
            terminal.accessMedicalScheduling();
            assertEquals(2, agenda.getSchedulingDownloads());
        }

        @Test
        @DisplayName("Un fallo de conexión lanza ConnectException; no puede programarse la cita hasta descargarla")
        void connectionFailure() throws Exception {
            terminal.setMedicalAppointmentsScheduling(new AgendaConnectionFailureDouble());
            advanceTo(PRESCRIPTION_SENT);

            assertThrows(ConnectException.class, terminal::accessMedicalScheduling);
            assertThrows(ProceduralException.class, () -> terminal.setNextRevision(nextRevisionDate(),
                    NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS));

            terminal.setMedicalAppointmentsScheduling(agenda);
            terminal.accessMedicalScheduling();
            assertEquals(1, agenda.getSchedulingDownloads());
        }
    }

    @Nested
    @DisplayName("setNextRevision")
    class SetNextRevision {

        @BeforeEach
        void accessTheAgenda() throws Exception {
            advanceTo(SCHEDULING_ACCESSED);
        }

        @Test
        @DisplayName("Registra en la agenda la cita con día, hora, médico, paciente y enfermedad")
        void registersTheAppointment() throws Exception {
            terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
            assertEquals(EXPECTED_APPOINTMENT, agenda.getLastRequest());
        }

        @Test
        @DisplayName("La agenda recibe una copia de la fecha (copia defensiva)")
        void sendsACopyOfTheDate() throws Exception {
            Date date = nextRevisionDate();
            terminal.setNextRevision(date, NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
            date.setTime(0);
            assertEquals(nextRevisionDate(), agenda.getLastRequest().date());
        }

        @Test
        @DisplayName("Admite una cita más tarde en el día de hoy")
        void acceptsLaterToday() throws Exception {
            terminal.setNextRevision(dateIn(0), LocalTime.of(18, 0), FAMILY_DOCTOR, CIP, ILLNESS);
            assertEquals(LocalTime.of(18, 0), agenda.getLastRequest().hour());
        }

        static Stream<Arguments> incorrectAppointments() {
            return Stream.of(
                    Arguments.of("sin día", null, NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS),
                    Arguments.of("sin hora", nextRevisionDate(), null, FAMILY_DOCTOR, CIP, ILLNESS),
                    Arguments.of("ayer", dateIn(-1), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS),
                    Arguments.of("hoy, antes de ahora", dateIn(0), LocalTime.of(9, 0), FAMILY_DOCTOR, CIP, ILLNESS),
                    Arguments.of("hoy, justo ahora", dateIn(0), LocalTime.of(10, 0), FAMILY_DOCTOR, CIP, ILLNESS),
                    Arguments.of("otro médico", nextRevisionDate(), NEXT_REVISION_TIME, OTHER_DOCTOR, CIP, ILLNESS),
                    Arguments.of("otro paciente", nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, OTHER_CIP,
                            ILLNESS),
                    Arguments.of("paciente null", nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, null, ILLNESS),
                    Arguments.of("otra enfermedad", nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP,
                            OTHER_ILLNESS),
                    Arguments.of("enfermedad null", nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, null));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("incorrectAppointments")
        @DisplayName("Datos incorrectos o una cita en el pasado lanzan BadMedicalAppointmentException sin contactar con la agenda")
        void incorrectAppointment(String scenario, Date date, LocalTime hour, int doctor,
                                  HealthCardID patient, String illness) {
            assertThrows(BadMedicalAppointmentException.class,
                    () -> terminal.setNextRevision(date, hour, doctor, patient, illness));
            assertNull(agenda.getLastRequest());
        }

        @Test
        @DisplayName("Si la agenda rechaza la cita se propaga BadMedicalAppointmentException y puede reintentarse")
        void unavailableDateCanBeRetried() throws Exception {
            terminal.setMedicalAppointmentsScheduling(new AgendaUnavailableDateDouble());
            assertThrows(BadMedicalAppointmentException.class, () -> terminal.setNextRevision(nextRevisionDate(),
                    NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS));

            AgendaSuccessDouble availableAgenda = new AgendaSuccessDouble();
            terminal.setMedicalAppointmentsScheduling(availableAgenda);
            terminal.accessMedicalScheduling();
            terminal.setNextRevision(dateIn(NEXT_REVISION_DAYS + 1), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
            assertEquals(dateIn(NEXT_REVISION_DAYS + 1), availableAgenda.getLastRequest().date());
        }

        @Test
        @DisplayName("Un fallo de conexión al registrar la cita lanza ConnectException")
        void connectionFailure() {
            terminal.setMedicalAppointmentsScheduling(new AgendaSetRevisionConnectionFailureDouble());
            assertThrows(ConnectException.class, () -> terminal.setNextRevision(nextRevisionDate(),
                    NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS));
            assertThrows(ProceduralException.class, terminal::finishRevision);
        }

        @Test
        @DisplayName("Una vez programada no puede volver a programarse (ProceduralException)")
        void cannotBeSetTwice() throws Exception {
            terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS);
            assertThrows(ProceduralException.class, () -> terminal.setNextRevision(dateIn(70),
                    NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS));
            assertEquals(EXPECTED_APPOINTMENT, agenda.getLastRequest());
        }
    }

    @Nested
    @DisplayName("setNextRevision(día, hora)")
    class SetNextRevisionWithDateAndHour {

        @BeforeEach
        void accessTheAgenda() throws Exception {
            advanceTo(SCHEDULING_ACCESSED);
        }

        @Test
        @DisplayName("Recopila automáticamente el médico, el paciente y la enfermedad de la revisión")
        void gathersTheRemainingData() throws Exception {
            terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME);
            assertEquals(EXPECTED_APPOINTMENT, agenda.getLastRequest());
        }

        @Test
        @DisplayName("Utiliza el médico de familia que consta en la HCE")
        void usesTheFamilyDoctorOfTheHistory() throws Exception {
            terminal.getMedicalHistory().setNewDoctor(OTHER_DOCTOR);
            terminal.setNextRevision(nextRevisionDate(), NEXT_REVISION_TIME);
            assertEquals(OTHER_DOCTOR, agenda.getLastRequest().doctor());
        }

        @Test
        @DisplayName("Valida la cita igual que la versión completa (BadMedicalAppointmentException)")
        void validatesTheAppointment() {
            assertThrows(BadMedicalAppointmentException.class,
                    () -> terminal.setNextRevision(dateIn(-1), NEXT_REVISION_TIME));
            assertThrows(BadMedicalAppointmentException.class, () -> terminal.setNextRevision(null, NEXT_REVISION_TIME));
            assertNull(agenda.getLastRequest());
        }
    }

    @Nested
    @DisplayName("finishRevision")
    class FinishRevision {

        @Test
        @DisplayName("Finaliza la revisión y deja el terminal libre para el siguiente paciente")
        void freesTheTerminal() throws Exception {
            advanceTo(NEXT_REVISION_SET);
            clearScreen();

            terminal.finishRevision();

            assertTrue(screenOutput().contains("finalizada"));
            assertNull(terminal.getMedicalHistory());
            assertNull(terminal.getMedicalPrescription());
            terminal.initRevision(OTHER_CIP, OTHER_ILLNESS);
            assertEquals(OTHER_CIP, terminal.getMedicalHistory().getCip());
        }

        @Test
        @DisplayName("Sin la próxima revisión programada lanza ProceduralException")
        void requiresTheNextRevision() throws Exception {
            advanceTo(SCHEDULING_ACCESSED);
            assertThrows(ProceduralException.class, terminal::finishRevision);
            assertNotNull(terminal.getMedicalHistory());
        }

        @Test
        @DisplayName("Tras finalizar, los eventos de la revisión anterior lanzan ProceduralException")
        void previousRevisionEventsAreRejected() throws Exception {
            advanceTo(REVISION_FINISHED);
            assertAll(
                    () -> assertThrows(ProceduralException.class, terminal::sendHistoryAndPrescription),
                    () -> assertThrows(ProceduralException.class, () -> terminal.setNextRevision(
                            nextRevisionDate(), NEXT_REVISION_TIME, FAMILY_DOCTOR, CIP, ILLNESS)),
                    () -> assertThrows(ProceduralException.class, terminal::finishRevision));
        }
    }
}
