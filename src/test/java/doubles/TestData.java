package doubles;

import data.DigitalSignature;
import data.HealthCardID;
import data.ProductID;
import data.ePrescripCode;
import medicalconsultation.MedicalHistory;
import medicalconsultation.MedicalPrescription;
import medicalconsultation.MedicalReport;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Datos de prueba compartidos por las clases de test y por los dobles.
 * <p>
 * Escenario: revisión de un paciente crónico con diabetes tipo 2. Su prescripción vigente
 * contiene metformina y atorvastatina; durante la revisión el médico elimina la atorvastatina,
 * ajusta la dosis de metformina e incorpora sitagliptina.
 * <p>
 * Los constructores del dominio lanzan excepciones comprobadas; aquí se convierten en
 * {@link IllegalStateException} porque un dato de prueba mal escrito es un error del propio
 * test, no una situación a probar.
 */
public final class TestData {

    // --- Reloj fijo: «ahora» es el 10/03/2026 a las 10:00 (hora de Madrid) ---
    public static final ZoneId ZONE = ZoneId.of("Europe/Madrid");
    public static final Instant NOW = Instant.parse("2026-03-10T09:00:00Z");
    public static final Clock FIXED_CLOCK = Clock.fixed(NOW, ZONE);
    public static final LocalDate TODAY = LocalDate.now(FIXED_CLOCK);

    // --- Paciente, médico y enfermedad ---
    public static final String ILLNESS = "Diabetes mellitus tipo 2";
    public static final String OTHER_ILLNESS = "Hipertensión arterial";
    public static final int FAMILY_DOCTOR = 280512;   // número de colegiado del médico de familia
    public static final int OTHER_DOCTOR = 280999;

    public static final HealthCardID CIP = healthCardID("BBBBBBBBQR648597");
    public static final HealthCardID OTHER_CIP = healthCardID("CCCCCCCCPS123456");

    // --- Medicamentos ---
    public static final ProductID METFORMIN = productID("847000000011");      // en la prescripción vigente
    public static final ProductID ATORVASTATIN = productID("847000000028");   // en la prescripción vigente
    public static final ProductID SITAGLIPTIN = productID("847000000035");    // nuevo en la revisión
    public static final ProductID UNKNOWN_PRODUCT = productID("847000000999"); // nunca prescrito

    // --- HCE e informe de la última prueba diagnóstica ---
    public static final String HISTORY_BACKGROUND = "Diagnóstico de diabetes tipo 2 en 2019";
    public static final String TECHNICIAN = "Laura Puig";
    public static final String DIAGN_RESULTS = "HbA1c 7,9 %: control glucémico insuficiente";
    public static final String DIAGN_TEST_ASSESSMENT = "La HbA1c confirma un mal control glucémico";
    public static final String MEDICAL_ASSESSMENT = "Buena adherencia al tratamiento; se ajusta la pauta";

    // --- Prescripción vigente y código de tratamiento que asigna el HNS al registrar la nueva ---
    public static final ePrescripCode CURRENT_CODE = prescCode("CT0000012345");
    public static final ePrescripCode NEW_TREATMENT_CODE = prescCode("CT0000067890");

    // --- Cambios que introduce el médico durante la edición ---
    public static final float NEW_METFORMIN_DOSE = 2f;
    public static final int SITAGLIPTIN_PACKAGES = 3;
    public static final int TREATMENT_DAYS = 90;      // días hasta la fecha de finalización del tratamiento

    // --- Próxima revisión ---
    public static final int NEXT_REVISION_DAYS = 60;
    public static final LocalTime NEXT_REVISION_TIME = LocalTime.of(10, 30);

    private TestData() {
    }

    // ------------------------------------------------------------------ Fábricas de clases valor

    /** Firma electrónica del médico de familia (cada llamada devuelve una instancia nueva). */
    public static DigitalSignature doctorSignature() {
        return build(() -> new DigitalSignature(new byte[]{0x4D, 0x44, 0x28, 0x05, 0x12}));
    }

    public static HealthCardID healthCardID(String code) {
        return build(() -> new HealthCardID(code));
    }

    public static ProductID productID(String code) {
        return build(() -> new ProductID(code));
    }

    public static ePrescripCode prescCode(String code) {
        return build(() -> new ePrescripCode(code));
    }

    // ------------------------------------------------------------------ Fechas

    /** @return la fecha (a las 00:00 de Madrid) situada {@code days} días después de hoy */
    public static Date dateIn(int days) {
        return Date.from(TODAY.plusDays(days).atStartOfDay(ZONE).toInstant());
    }

    /** @return la fecha de finalización del nuevo tratamiento */
    public static Date treatmentEndDate() {
        return dateIn(TREATMENT_DAYS);
    }

    /** @return el día de la próxima revisión */
    public static Date nextRevisionDate() {
        return dateIn(NEXT_REVISION_DAYS);
    }

    // ------------------------------------------------------------------ Pautas introducidas por el médico

    /** Pauta de la sitagliptina: antes de comer, 90 días, 1 comprimido cada día, sin masticar. */
    public static String[] sitagliptinGuidelines() {
        return new String[]{"BEFORELUNCH", "90", "1", "1", "DAY", "No masticar"};
    }

    // ------------------------------------------------------------------ Objetos que devuelve el HNS

    /** HCE con antecedentes y un informe completo de la última prueba diagnóstica. */
    public static MedicalHistory medicalHistory(HealthCardID cip) {
        return build(() -> {
            MedicalHistory history = medicalHistoryWithoutReports(cip);
            history.addMedicalReport(new MedicalReport(cip, FAMILY_DOCTOR, ILLNESS, TECHNICIAN, DIAGN_RESULTS));
            return history;
        });
    }

    /** HCE con antecedentes pero sin ningún informe de pruebas diagnósticas. */
    public static MedicalHistory medicalHistoryWithoutReports(HealthCardID cip) {
        return build(() -> {
            MedicalHistory history = new MedicalHistory(cip, FAMILY_DOCTOR);
            history.addMedicalHistoryAnnotations(HISTORY_BACKGROUND);
            return history;
        });
    }

    /** HCE cuyo último informe está incompleto (sin valoración de resultados). */
    public static MedicalHistory medicalHistoryWithIncompleteReport(HealthCardID cip) {
        return build(() -> {
            MedicalHistory history = medicalHistory(cip);
            MedicalReport incomplete = new MedicalReport(cip, FAMILY_DOCTOR, ILLNESS);
            incomplete.setNameTech(TECHNICIAN);
            history.addMedicalReport(incomplete);
            return history;
        });
    }

    /** Prescripción vigente: metformina y atorvastatina, con el código del periodo anterior. */
    public static MedicalPrescription currentPrescription(HealthCardID cip, String illness) {
        return build(() -> {
            MedicalPrescription prescription = new MedicalPrescription(cip, FAMILY_DOCTOR, illness);
            prescription.addLine(METFORMIN, new String[]{"DURINGBREAKFAST", "90", "1", "12", "HOUR",
                    "Tomar con alimentos"}, 2);
            prescription.addLine(ATORVASTATIN, new String[]{"AFTERDINNER", "180", "0.5", "1", "DAY"}, 1);
            prescription.setPrescCode(CURRENT_CODE);
            prescription.setPrescDate(dateIn(-90));
            prescription.setEndDate(dateIn(2));
            return prescription;
        });
    }

    // ------------------------------------------------------------------ Utilidad

    @FunctionalInterface
    private interface Factory<T> {
        T create() throws Exception;
    }

    private static <T> T build(Factory<T> factory) {
        try {
            return factory.create();
        } catch (Exception e) {
            throw new IllegalStateException("Dato de prueba incorrecto", e);
        }
    }
}
