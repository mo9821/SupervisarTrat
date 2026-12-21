# HCE · Supervisar tratamiento

Práctica de Ingeniería de Software (curso 2025/2026): diseño y pruebas unitarias del caso de uso
«Supervisar tratamiento» del sistema integral personalizado de la Historia Clínica Electrónica
para pacientes crónicos.

## Requisitos

- JDK 21 (LTS)
- Maven 3.9+ (o el Maven integrado en IntelliJ IDEA)
- Dependencias de test: JUnit 5 (Jupiter + params). No se usa Mockito: los dobles son propios.

## Uso

En IntelliJ IDEA: *File → Open* sobre la carpeta del proyecto (se importa como proyecto Maven) y
*Run 'All Tests'* sobre `src/test/java`. Desde la consola:

```bash
mvn test      # compila y ejecuta los 762 tests
mvn verify    # además genera el informe de cobertura en target/site/jacoco/index.html
```

## Estructura

```
src/main/java
├── data                      clases valor inmutables: HealthCardID, ProductID, ePrescripCode, DigitalSignature
│   └── exceptions            NullArgumentException, IncorrectFormatException
├── services                  HealthNationalService, MedicalAppointmentsScheduling
│   └── exceptions            excepciones de los servicios externos
└── medicalconsultation       dominio + ConsultationTerminal (controlador de fachada)
    └── exceptions            excepciones del dominio y del caso de uso (ProceduralException, ...)
src/test/java
├── data                      tests de las clases valor (interfaces de test con métodos default)
├── medicalconsultation       tests del dominio y del controlador (por fases del caso de uso)
└── doubles                   dobles de los servicios (uno por escenario) y datos de prueba
```

## Formatos de los identificadores

| Clase           | Formato admitido                                   | Ejemplo            |
|-----------------|----------------------------------------------------|--------------------|
| `HealthCardID`  | 16 caracteres alfanuméricos (ASCII)                | `BBBBBBBBQR648597` |
| `ProductID`     | UPC-A: 12 dígitos                                  | `036000291452`     |
| `ePrescripCode` | 2 letras mayúsculas + 10 dígitos                   | `CT0000012345`     |
| `DigitalSignature` | array de bytes no vacío (copias defensivas)     | —                  |

Pautas de `addLine`/`enterMedicineWithGuidelines` (`String[] instruct`, en orden): momento del día,
duración (días), dosis, frecuencia, unidad de frecuencia y, opcionalmente, instrucciones.
Ejemplo: `{"AFTERBREAKFAST", "30", "1", "24", "HOUR", "Tomar con agua"}`.

## Orden de los eventos (precondiciones)

Los eventos fuera de orden lanzan `ProceduralException`. Las precondiciones se han deducido del DSS
del enunciado; conviene contrastarlas con `ModeloCasosUsoHCE-ParteContratos.pdf`.

| Evento | Se admite… |
|---|---|
| `initRevision` | sin ninguna revisión en curso |
| `getLastDiagnTest`, `enterMedicalAssessInHistory`, `initMedicalPrescriptionEdition` | con la revisión iniciada y antes de editar la prescripción |
| `enterDiagnTestAssess` | además, tras consultar el informe con `getLastDiagnTest` |
| `removeLine`, `modifyDoseInLine`, `enterMedicineWithGuidelines`, `enterTreatmentEndingDate` | durante la edición, sin una eliminación pendiente de confirmar |
| `confirmDecision` | sólo con una eliminación pendiente (tras `removeLine`) |
| `finishMedicalPrescriptionEdition` | durante la edición, tras introducir la fecha de finalización |
| `stampeeSignature` | con la edición finalizada |
| `sendHistoryAndPrescription` | con la prescripción firmada |
| `accessMedicalScheduling` | tras el envío al HNS (repetible) |
| `setNextRevision` | tras consultar la agenda |
| `finishRevision` | con la próxima revisión programada |

Un evento que falla no cambia la fase del caso de uso, por lo que puede reintentarse.
