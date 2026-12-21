package medicalconsultation;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import medicalconsultation.exceptions.IncorrectEndingDateException;
import medicalconsultation.exceptions.IncorrectParametersException;
import medicalconsultation.exceptions.IncorrectTakingGuidelinesException;
import medicalconsultation.exceptions.MedicalReportCorruptedException;
import medicalconsultation.exceptions.ProceduralException;
import medicalconsultation.exceptions.ProductAlreadyInPrescriptionException;
import medicalconsultation.exceptions.ProductNotInPrescriptionException;
import medicalconsultation.exceptions.eSignatureException;
import services.HealthNationalService;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;
import services.exceptions.IncorrectMedicalPrescriptionException;

import java.io.PrintStream;
import java.net.ConnectException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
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

    /** Días mínimos entre la fecha actual y la fecha de finalización del tratamiento. */
    public static final int MIN_TREATMENT_DAYS = 7;

    static final String DIAGN_TEST_ASSESSMENT_PREFIX = "[Valoración prueba diagnóstica] ";
    static final String MEDICAL_ASSESSMENT_PREFIX = "[Valoración revisión] ";

    /** Fases del caso de uso: cada evento de entrada sólo se admite en determinadas fases. */
    private enum Phase {
        IDLE("no hay ninguna revisión en curso"),
        REVISION_IN_PROGRESS("revisión iniciada: consulta y valoración de la HCE"),
        PRESCRIPTION_EDITION("edición de la prescripción en curso"),
        EDITION_FINISHED("edición de la prescripción finalizada"),
        PRESCRIPTION_SIGNED("prescripción firmada, pendiente de enviar al HNS"),
        PRESCRIPTION_SENT("HCE y prescripción registradas en el HNS");

        private final String description;

        Phase(String description) {
            this.description = description;
        }
    }

    // Colaboradores
    private HealthNationalService hns;
    private DigitalSignature doctorSignature;
    private final Clock clock;
    private final PrintStream screen;

    // Estado del caso de uso
    private Phase phase = Phase.IDLE;
    private HealthCardID cip;
    private String illness;
    private MedicalHistory medicalHistory;
    private MedicalPrescription medicalPrescription;
    private MedicalReport consultedReport;
    private ProductID pendingRemoval;          // línea cuya eliminación espera confirmación
    private boolean endDateEntered;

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

    /**
     * Firma electrónica del médico que utiliza el terminal (p. ej. leída de su tarjeta).
     *
     * @param doctorSignature firma del médico, o {@code null} si no está disponible
     */
    public void setDoctorSignature(DigitalSignature doctorSignature) {
        this.doctorSignature = doctorSignature;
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

    /** El médico inicia la edición de la prescripción médica de la enfermedad en revisión. */
    public void initMedicalPrescriptionEdition() throws ProceduralException {
        requirePhase("initMedicalPrescriptionEdition", Phase.REVISION_IN_PROGRESS);
        phase = Phase.PRESCRIPTION_EDITION;
        screen.println("Edición de la prescripción médica: " + medicalPrescription);
    }

    /**
     * El médico introduce un medicamento con sus pautas y la cantidad de envases: se crea una
     * nueva línea de prescripción.
     */
    public void enterMedicineWithGuidelines(ProductID prodID, String[] instruct, int qt)
            throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException,
            IncorrectParametersException, ProceduralException {
        requireEditionWithoutPendingDecision("enterMedicineWithGuidelines");
        createMedPrescriptionLine(prodID, instruct, qt);
        screen.println("Línea de prescripción insertada: " + prodID.getProductCode());
    }

    /** Reemplaza la dosis de la línea de prescripción del producto indicado. */
    public void modifyDoseInLine(ProductID prodID, float newDose)
            throws ProductNotInPrescriptionException, IncorrectTakingGuidelinesException, ProceduralException {
        requireEditionWithoutPendingDecision("modifyDoseInLine");
        medicalPrescription.modifyDoseInLine(prodID, newDose);
    }

    /**
     * Solicita la eliminación de la línea del producto indicado. La línea no se elimina hasta
     * que el médico lo confirma con {@link #confirmDecision(char)}; mientras tanto no se admite
     * ningún otro evento de edición.
     */
    public void removeLine(ProductID prodID) throws ProductNotInPrescriptionException, ProceduralException {
        requireEditionWithoutPendingDecision("removeLine");
        medicalPrescription.getPrescriptionLine(prodID);   // el producto debe estar en la prescripción
        pendingRemoval = prodID;
        screen.println("¿Confirma la eliminación del producto " + prodID.getProductCode() + "? (s/n)");
    }

    /**
     * El médico confirma ({@code 's'}/{@code 'y'}) o cancela ({@code 'n'}) la eliminación pendiente,
     * sin distinguir mayúsculas.
     *
     * @throws IncorrectParametersException si la respuesta no es válida; la eliminación sigue pendiente
     */
    public void confirmDecision(char y) throws ProceduralException, IncorrectParametersException {
        requirePhase("confirmDecision", Phase.PRESCRIPTION_EDITION);
        if (pendingRemoval == null) {
            throw new ProceduralException("confirmDecision(): no hay ninguna eliminación pendiente de confirmar");
        }
        switch (Character.toLowerCase(y)) {
            case 's', 'y' -> removePendingLine();
            case 'n' -> {
                screen.println("Eliminación cancelada: " + pendingRemoval.getProductCode());
                pendingRemoval = null;
            }
            default -> throw new IncorrectParametersException(
                    "Respuesta no válida '" + y + "': se espera s/y (sí) o n (no)");
        }
    }

    /** El médico introduce la fecha de finalización del tratamiento; la de prescripción es la actual. */
    public void enterTreatmentEndingDate(Date date) throws IncorrectEndingDateException, ProceduralException {
        requireEditionWithoutPendingDecision("enterTreatmentEndingDate");
        setPrescDateAndEndDate(date);
        endDateEntered = true;
        screen.println("Prescripción médica lista para firmar");
    }

    /** El médico finaliza la edición: se muestran la HCE y la prescripción en modo de sólo lectura. */
    public void finishMedicalPrescriptionEdition() throws ProceduralException {
        requireEditionWithoutPendingDecision("finishMedicalPrescriptionEdition");
        if (!endDateEntered) {
            throw new ProceduralException("finishMedicalPrescriptionEdition(): falta introducir la fecha "
                    + "de finalización del tratamiento (enterTreatmentEndingDate)");
        }
        phase = Phase.EDITION_FINISHED;
        screen.println("HCE (sólo lectura): " + medicalHistory);
        screen.println("Prescripción (sólo lectura): " + medicalPrescription);
    }

    /** El médico estampa su firma electrónica en la prescripción médica. */
    public void stampeeSignature() throws eSignatureException, ProceduralException {
        requirePhase("stampeeSignature", Phase.EDITION_FINISHED);
        if (doctorSignature == null) {
            throw new eSignatureException("El terminal no dispone de la firma electrónica del médico");
        }
        medicalPrescription.setESign(doctorSignature);
        phase = Phase.PRESCRIPTION_SIGNED;
    }

    /**
     * Transmite la HCE y la prescripción al HNS para su registro. El HNS asigna un código de
     * tratamiento y devuelve la prescripción registrada, que sustituye a la copia local.
     * Si el envío falla, el terminal sigue en la misma fase y puede reintentarse.
     *
     * @return la prescripción médica validada y registrada por el HNS
     */
    public MedicalPrescription sendHistoryAndPrescription()
            throws ConnectException, HealthCardIDException, AnyCurrentPrescriptionException,
            IncorrectMedicalPrescriptionException, ProceduralException {
        requirePhase("sendHistoryAndPrescription", Phase.PRESCRIPTION_SIGNED);
        medicalPrescription = requireHNS().sendHistoryAndPrescription(cip, medicalHistory, illness,
                medicalPrescription);
        phase = Phase.PRESCRIPTION_SENT;
        return medicalPrescription;
    }

    // ------------------------------------------------------------------ Operaciones internas

    /** Crea la línea de prescripción del medicamento y la incorpora a la prescripción. */
    private void createMedPrescriptionLine(ProductID prodID, String[] instruct, int qt)
            throws ProductAlreadyInPrescriptionException, IncorrectTakingGuidelinesException,
            IncorrectParametersException {
        medicalPrescription.addLine(prodID, instruct, qt);
    }

    /**
     * Establece la fecha actual como fecha de prescripción y {@code date} como fecha de
     * finalización, que debe estar al menos {@value #MIN_TREATMENT_DAYS} días en el futuro.
     */
    private void setPrescDateAndEndDate(Date date) throws IncorrectEndingDateException {
        if (date == null) {
            throw new IncorrectEndingDateException("Falta la fecha de finalización del tratamiento");
        }
        LocalDate today = LocalDate.now(clock);
        LocalDate endDate = toLocalDate(date);
        if (endDate.isBefore(today)) {
            throw new IncorrectEndingDateException("La fecha de finalización " + endDate + " está en el pasado");
        }
        if (endDate.isBefore(today.plusDays(MIN_TREATMENT_DAYS))) {
            throw new IncorrectEndingDateException("La fecha de finalización " + endDate
                    + " es la actual o está demasiado cercana (mínimo " + MIN_TREATMENT_DAYS + " días)");
        }
        medicalPrescription.setPrescDate(Date.from(clock.instant()));
        medicalPrescription.setEndDate(date);
    }

    private void removePendingLine() {
        try {
            medicalPrescription.removeLine(pendingRemoval);
        } catch (ProductNotInPrescriptionException e) {
            // No puede ocurrir: removeLine() comprobó que el producto existe y, mientras la decisión
            // está pendiente, no se admite ningún otro evento que modifique la prescripción.
            throw new IllegalStateException(e);
        }
        screen.println("Línea de prescripción eliminada: " + pendingRemoval.getProductCode());
        pendingRemoval = null;
    }

    /** Convierte la fecha en un día del calendario según la zona horaria del terminal. */
    private LocalDate toLocalDate(Date date) {
        return Instant.ofEpochMilli(date.getTime()).atZone(clock.getZone()).toLocalDate();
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

    private void requireEditionWithoutPendingDecision(String event) throws ProceduralException {
        requirePhase(event, Phase.PRESCRIPTION_EDITION);
        if (pendingRemoval != null) {
            throw new ProceduralException(event + "(): hay una eliminación pendiente de confirmar (confirmDecision)");
        }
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
