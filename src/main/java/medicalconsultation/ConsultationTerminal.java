package medicalconsultation;

import data.HealthCardID;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.MedicalReportCorruptedException;
import medicalconsultation.exceptions.ProceduralException;
import services.HealthNationalService;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;

import java.io.PrintStream;
import java.net.ConnectException;
import java.time.Clock;
import java.util.Objects;

/**
 * Controlador de fachada (patrón Controlador, GRASP) del caso de uso «Supervisar tratamiento».
 * <p>
 * Representa el terminal de la consulta médica: recibe los eventos de entrada de la interfaz de
 * usuario, delega el trabajo en las clases del dominio y en los servicios externos, y controla
 * el orden de los eventos mediante una máquina de estados ({@link Phase}). Un evento invocado
 * fuera de su fase lanza {@link ProceduralException}.
 */
public class ConsultationTerminal {

    static final String DIAGN_TEST_ASSESSMENT_PREFIX = "[Valoración prueba diagnóstica] ";
    static final String MEDICAL_ASSESSMENT_PREFIX = "[Valoración revisión] ";

    /** Fases del caso de uso: cada evento de entrada sólo se admite en determinadas fases. */
    private enum Phase {
        IDLE("no hay ninguna revisión en curso"),
        REVISION_IN_PROGRESS("revisión iniciada: consulta y valoración de la HCE");

        private final String description;

        Phase(String description) {
            this.description = description;
        }
    }

    // Colaboradores
    private HealthNationalService hns;
    private final Clock clock;
    private final PrintStream screen;

    // Estado del caso de uso
    private Phase phase = Phase.IDLE;
    private HealthCardID cip;
    private String illness;
    private MedicalHistory medicalHistory;
    private MedicalPrescription medicalPrescription;
    private MedicalReport consultedReport;

    /** Terminal con el reloj del sistema que muestra la información por la salida estándar. */
    public ConsultationTerminal() {
        this(Clock.systemDefaultZone(), System.out);
    }

    /**
     * @param clock  reloj que proporciona la fecha y hora actuales (inyectable para los tests)
     * @param screen pantalla del terminal donde se presenta la información
     */
    public ConsultationTerminal(Clock clock, PrintStream screen) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.screen = Objects.requireNonNull(screen, "screen");
    }

    // ------------------------------------------------------------------ Inyección de dependencias

    public void setHealthNationalService(HealthNationalService hns) {
        this.hns = Objects.requireNonNull(hns, "hns");
    }

    // ------------------------------------------------------------------ Eventos de entrada

    /**
     * Inicia la revisión del paciente descargando del HNS su HCE y su prescripción para la
     * enfermedad indicada. El estado del terminal sólo cambia si ambas descargas tienen éxito.
     */
    public void initRevision(HealthCardID cip, String illness)
            throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException,
            ProceduralException, IncorrectParametersException {
        requirePhase("initRevision", Phase.IDLE);
        ArgumentValidator.requireNonNull(cip, "el CIP del paciente");
        ArgumentValidator.requireText(illness, "la enfermedad");

        HealthNationalService service = requireHNS();
        MedicalHistory history = service.getMedicalHistory(cip);
        MedicalPrescription prescription = service.getMedicalPrescription(cip, illness);

        this.cip = cip;
        this.illness = illness;
        this.medicalHistory = history;
        this.medicalPrescription = prescription;
        phase = Phase.REVISION_IN_PROGRESS;
    }

    /** Presenta en pantalla el informe de la última prueba diagnóstica del paciente. */
    public void getLastDiagnTest() throws MedicalReportCorruptedException, ProceduralException {
        requirePhase("getLastDiagnTest", Phase.REVISION_IN_PROGRESS);
        MedicalReport report = medicalHistory.getLastMedicalReport().orElseThrow(() ->
                new MedicalReportCorruptedException("La HCE no contiene el informe de ninguna prueba diagnóstica"));
        if (!report.isComplete()) {
            throw new MedicalReportCorruptedException(
                    "El informe de la última prueba diagnóstica está incompleto o dañado");
        }
        screen.println("Informe de la última prueba diagnóstica:");
        screen.println(report);
        consultedReport = report;
    }

    /** El médico introduce en la HCE su valoración de la última prueba diagnóstica. */
    public void enterDiagnTestAssess(String assessTest) throws ProceduralException, IncorrectParametersException {
        requirePhase("enterDiagnTestAssess", Phase.REVISION_IN_PROGRESS);
        if (consultedReport == null) {
            throw new ProceduralException("enterDiagnTestAssess(): antes hay que consultar el informe "
                    + "de la última prueba diagnóstica (getLastDiagnTest)");
        }
        ArgumentValidator.requireText(assessTest, "la valoración de la prueba diagnóstica");
        medicalHistory.addMedicalHistoryAnnotations(DIAGN_TEST_ASSESSMENT_PREFIX + assessTest);
    }

    /** El médico reporta en la HCE las valoraciones observadas durante la revisión. */
    public void enterMedicalAssessInHistory(String assess) throws ProceduralException, IncorrectParametersException {
        requirePhase("enterMedicalAssessInHistory", Phase.REVISION_IN_PROGRESS);
        ArgumentValidator.requireText(assess, "la valoración de la revisión");
        medicalHistory.addMedicalHistoryAnnotations(MEDICAL_ASSESSMENT_PREFIX + assess);
    }

    // ------------------------------------------------------------------ Control del orden de los eventos

    private void requirePhase(String event, Phase... allowedPhases) throws ProceduralException {
        for (Phase allowed : allowedPhases) {
            if (phase == allowed) {
                return;
            }
        }
        throw new ProceduralException(event + "(): no se puede ejecutar en la fase actual ("
                + phase.description + ")");
    }

    private HealthNationalService requireHNS() {
        if (hns == null) {
            throw new IllegalStateException("No se ha inyectado el servicio HealthNationalService");
        }
        return hns;
    }

    // ------------------------------------------------------------------ Consultas

    /** @return la HCE del paciente en revisión, o {@code null} si no hay ninguna revisión en curso */
    public MedicalHistory getMedicalHistory() {
        return medicalHistory;
    }

    /** @return la prescripción del paciente en revisión, o {@code null} si no hay ninguna revisión en curso */
    public MedicalPrescription getMedicalPrescription() {
        return medicalPrescription;
    }
}
