package medicalconsultation;

import doubles.AgendaSuccessDouble;
import doubles.HNSSuccessDouble;
import doubles.TestData;
import org.junit.jupiter.api.BeforeEach;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Base de los tests de {@link ConsultationTerminal}: crea un terminal con reloj fijo, una pantalla
 * capturable y los dobles de éxito de los servicios. Cada test sustituye el doble que necesite
 * para su escenario antes de avanzar en el caso de uso.
 */
abstract class ConsultationTerminalTestBase {

    protected ConsultationTerminal terminal;
    protected HNSSuccessDouble hns;
    protected AgendaSuccessDouble agenda;
    private ByteArrayOutputStream screen;

    @BeforeEach
    void createTerminal() {
        screen = new ByteArrayOutputStream();
        terminal = new ConsultationTerminal(TestData.FIXED_CLOCK, new PrintStream(screen, true, StandardCharsets.UTF_8));
        hns = new HNSSuccessDouble();
        agenda = new AgendaSuccessDouble();
        terminal.setHealthNationalService(hns);
        terminal.setMedicalAppointmentsScheduling(agenda);
        terminal.setDoctorSignature(TestData.doctorSignature());
    }

    /** Ejecuta, en el orden del DSS, todos los eventos necesarios para completar el paso indicado. */
    protected void advanceTo(UseCaseStep step) throws Exception {
        UseCaseStep.advance(terminal, step);
    }

    /** @return lo que el terminal ha mostrado en pantalla desde el último {@link #clearScreen()} */
    protected String screenOutput() {
        return screen.toString(StandardCharsets.UTF_8);
    }

    protected void clearScreen() {
        screen.reset();
    }
}
