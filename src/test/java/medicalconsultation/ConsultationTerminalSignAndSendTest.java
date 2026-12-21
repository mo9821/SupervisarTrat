package medicalconsultation;

import doubles.HNSIncorrectPrescriptionDouble;
import doubles.HNSRegisteredCopyDouble;
import doubles.HNSSendConnectionFailureDouble;
import doubles.HNSSendNoCurrentPrescriptionDouble;
import doubles.HNSSendUnregisteredPatientDouble;
import doubles.HNSSuccessDouble;
import medicalconsultation.exceptions.ProceduralException;
import medicalconsultation.exceptions.eSignatureException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import services.HealthNationalService;
import services.exceptions.AnyCurrentPrescriptionException;
import services.exceptions.HealthCardIDException;
import services.exceptions.IncorrectMedicalPrescriptionException;

import java.net.ConnectException;
import java.util.Date;
import java.util.stream.Stream;

import static doubles.TestData.*;
import static medicalconsultation.UseCaseStep.*;
import static org.junit.jupiter.api.Assertions.*;

/** Pasos 17-20 del DSS: firma electrónica y envío de la HCE y la prescripción al HNS. */
@DisplayName("ConsultationTerminal · firma y envío al HNS (pasos 17-20)")
class ConsultationTerminalSignAndSendTest extends ConsultationTerminalTestBase {

    @Nested
    @DisplayName("stampeeSignature")
    class StampeeSignature {

        @Test
        @DisplayName("Incorpora la firma electrónica del médico a la prescripción")
        void signsThePrescription() throws Exception {
            advanceTo(EDITION_FINISHED);
            assertNull(terminal.getMedicalPrescription().getESign());

            terminal.stampeeSignature();

            assertEquals(doctorSignature(), terminal.getMedicalPrescription().getESign());
        }

        @Test
        @DisplayName("Sin firma disponible lanza eSignatureException; al disponer de ella puede firmarse")
        void withoutSignature() throws Exception {
            terminal.setDoctorSignature(null);
            advanceTo(EDITION_FINISHED);

            assertThrows(eSignatureException.class, terminal::stampeeSignature);
            assertNull(terminal.getMedicalPrescription().getESign());

            terminal.setDoctorSignature(doctorSignature());
            terminal.stampeeSignature();
            assertEquals(doctorSignature(), terminal.getMedicalPrescription().getESign());
        }

        @Test
        @DisplayName("Una prescripción ya firmada no puede volver a firmarse (ProceduralException)")
        void cannotSignTwice() throws Exception {
            advanceTo(PRESCRIPTION_SIGNED);
            assertThrows(ProceduralException.class, terminal::stampeeSignature);
        }
    }

    @Nested
    @DisplayName("sendHistoryAndPrescription")
    class SendHistoryAndPrescription {

        @Test
        @DisplayName("Envía al HNS la HCE y la prescripción con todos los cambios de la revisión")
        void sendsTheUpdatedDocumentation() throws Exception {
            advanceTo(PRESCRIPTION_SIGNED);

            terminal.sendHistoryAndPrescription();

            assertEquals(1, hns.getSendCount());
            assertEquals(CIP, hns.getSentCip());
            assertEquals(ILLNESS, hns.getSentIllness());
            String history = hns.getSentHistory().getHistory();
            assertTrue(history.contains(DIAGN_TEST_ASSESSMENT) && history.contains(MEDICAL_ASSESSMENT));

            MedicalPrescription sent = hns.getSentPrescription();
            assertFalse(sent.containsProduct(ATORVASTATIN));
            assertEquals(NEW_METFORMIN_DOSE,
                    sent.getPrescriptionLine(METFORMIN).getTakingGuideline().getPosology().getDose());
            assertEquals(SITAGLIPTIN_PACKAGES, sent.getPrescriptionLine(SITAGLIPTIN).getQuantity());
            assertEquals(Date.from(NOW), sent.getPrescDate());
            assertEquals(treatmentEndDate(), sent.getEndDate());
            assertEquals(doctorSignature(), sent.getESign());
        }

        @Test
        @DisplayName("Devuelve la prescripción validada con el nuevo código de tratamiento")
        void returnsTheValidatedPrescription() throws Exception {
            advanceTo(PRESCRIPTION_SIGNED);

            MedicalPrescription validated = terminal.sendHistoryAndPrescription();

            assertEquals(NEW_TREATMENT_CODE, validated.getPrescCode());
            assertSame(validated, terminal.getMedicalPrescription());
        }

        @Test
        @DisplayName("La prescripción devuelta por el HNS sustituye a la copia local")
        void replacesTheLocalCopy() throws Exception {
            HNSRegisteredCopyDouble registeringHns = new HNSRegisteredCopyDouble();
            terminal.setHealthNationalService(registeringHns);
            advanceTo(PRESCRIPTION_SIGNED);
            MedicalPrescription edited = terminal.getMedicalPrescription();

            MedicalPrescription validated = terminal.sendHistoryAndPrescription();

            assertSame(registeringHns.getRegisteredPrescription(), validated);
            assertSame(validated, terminal.getMedicalPrescription());
            assertNotSame(edited, validated);
        }

        static Stream<Arguments> hnsFailures() {
            return Stream.of(
                    Arguments.of("prescripción incorrecta", new HNSIncorrectPrescriptionDouble(),
                            IncorrectMedicalPrescriptionException.class),
                    Arguments.of("fallo de conexión", new HNSSendConnectionFailureDouble(), ConnectException.class),
                    Arguments.of("paciente no registrado", new HNSSendUnregisteredPatientDouble(),
                            HealthCardIDException.class),
                    Arguments.of("sin prescripción vigente", new HNSSendNoCurrentPrescriptionDouble(),
                            AnyCurrentPrescriptionException.class));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("hnsFailures")
        @DisplayName("Si el HNS rechaza el envío se propaga su excepción y el envío puede reintentarse")
        void failedSendingCanBeRetried(String scenario, HealthNationalService failingHns,
                                       Class<? extends Exception> expected) throws Exception {
            terminal.setHealthNationalService(failingHns);
            advanceTo(PRESCRIPTION_SIGNED);

            assertThrows(expected, terminal::sendHistoryAndPrescription);
            assertEquals(CURRENT_CODE, terminal.getMedicalPrescription().getPrescCode());

            HNSSuccessDouble workingHns = new HNSSuccessDouble();
            terminal.setHealthNationalService(workingHns);
            assertEquals(NEW_TREATMENT_CODE, terminal.sendHistoryAndPrescription().getPrescCode());
            assertEquals(1, workingHns.getSendCount());
        }

        @Test
        @DisplayName("Una vez registrada, la documentación no se vuelve a enviar (ProceduralException)")
        void cannotSendTwice() throws Exception {
            advanceTo(PRESCRIPTION_SENT);
            assertThrows(ProceduralException.class, terminal::sendHistoryAndPrescription);
            assertEquals(1, hns.getSendCount());
        }
    }
}
