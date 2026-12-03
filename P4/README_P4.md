# P4 · Entrega de ATDD, TDD y pruebas orientadas a objetos

> **Plantilla de alumnado.** Sustituir los textos `[...]`, eliminar instrucciones auxiliares y conservar enlaces verificables. No copiar ejemplos de commits como si fueran propios. Este README se ubicará en `P4/README_P4.md` dentro del repositorio del grupo. Los enlaces a vídeos serán externos al repositorio.

## 1. Grupo, repositorio y estado

| Campo | Información |
|---|---|
| Integrantes | Pablo Meroño Herranz (`@Pablomh05`) — entrega individual |
| Repositorio | https://github.com/Pablomh05/P_CalSo_2026_Pablomh |
| Rama de integración / commit final | `main` / [hash / URL permanente] |
| Ruta de proyecto Maven | `P4/` |
| Fecha y versión de entrega | [Fecha, hash] |
| Resultados de ejecución final | [Tests JUnit: N; escenarios Cucumber: N; fallos: N; omitidos: N] |
| Workflow GitHub Actions | https://github.com/Pablomh05/P_CalSo_2026_Pablomh/actions/workflows/p4-ci-sonar.yml ([URL de ejecución final]) |
| SonarQube / Quality Gate CalSo | https://sast.inf.um.es/dashboard?id=CalSo-P4-PMH ([estado, fecha]) |

**Resumen de lo entregado (máximo 100 palabras):** [qué historias y escenarios se han realizado, qué limitaciones quedan y qué decisiones son relevantes].

## 2. Plan de trabajo y dependencias

| Incremento / HU / escenario | Responsable | Revisor | Dependencia y condición de inicio | Rama / PR | Estado |
|---|---|---|---|---|---|
| **Etapa 1: alumno 1, HU-01 y HU-02 hasta BDD-05d** | Pablo Meroño Herranz | Auto-revisión + CI (entrega individual) | Proyecto base compila (`c830d1f`) | `hu01` / [PR #1](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/pull/1) (`7641393`); `hu02` / [PR #2](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/pull/2) (`9d2b960` → `832f28a`) | **GREEN + UML HU-01 y HU-02** |
| **Etapa 2: alumno 2, HU-03 BDD-06–09, 10–12 y 13d** | Pablo Meroño Herranz | Auto-revisión + CI (entrega individual) | **Commit GREEN integrado de etapa 1 (`832f28a`)** | [PR final] | [GREEN + UML HU-03] |
| **HU-03: límites 15/15, 12/18, 18/12, 11/19 y 19/11 en JUnit** | Pablo Meroño Herranz | Auto-revisión + CI (entrega individual) | Dominio combinado | [tests/commits] | [resultados JUnit] |

**Commit de inicio de HU-02:** [`6d5da9d`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/6d5da9d). **Commit obligatorio de relevo de la etapa 1:** [`832f28a`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/832f28a). **Ejecución de regresión en ese commit:** [GitHub Actions #7 — Success](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/actions/runs/47101302409) (88 pruebas: 75 JUnit + 13 Cucumber). **UML de HU-02:** [`P4/docs/uml/hu02.md`](docs/uml/hu02.md) (commit [`31d0ea9`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/31d0ea9)). La etapa 2 comienza después; no se exige alternancia continua ni implementación simultánea. Para grupos de una persona, la misma persona realiza ambas etapas.

**Incidencias de coordinación:**
- Tras el merge de PR #2 (`9d2b960`), el análisis de SonarQube en `main` falló en [Actions #6](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/actions/runs/47099386809) por 2 *code smells*; se resolvieron en [`832f28a`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/832f28a) dejando la regresión y el Quality Gate en verde sin reescribir historial.
- El proyecto `CalSo-P4-PMH` figura inicialmente con `Sonar way` por defecto sin permisos de cambio para alumnado; se ha solicitado al profesorado la asignación de `CalSo-Practicas-QG` y `CalSo-QP`.

## 3. Política de commits y técnica elegida de auditoría

**Técnica elegida:** Historial de hitos verificables por escenario en ramas de trabajo (`hu01`, `hu02`, `hu03`) integradas mediante Pull Request hacia `main` sin reescritura de historial, acompañado de tabla de hashes permanentes y cortes UML evolutivos.

**Política adoptada antes del trabajo:**

1. **Granularidad:** Cada commit registra una única transición comprobable del ciclo ATDD o TDD (especificación `.feature` y glue inicial, prueba JUnit antes de producción, implementación mínima GREEN, refactorización con regresión GREEN, o automatización ATDD completa). Se separan pruebas e implementación, salvo en refactorizaciones que adapten llamadas a una interfaz interna ya existente.
2. **Mensajes:** usar obligatoriamente `TIPO HU-XX BDD-YY: descripción en español` e indicar hash real y resultados. Tipos: `ATDD-TEST`, `ATDD-FEAT`, `TDD-TEST`, `TDD-FEAT`, `TDD-REFACTOR`. Para un cambio de varios escenarios, usar `BDD-YY+BDD-ZZ` (ejemplo propio: [`fe70501`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/fe70501)).
3. **RED auténtico:** Cada prueba JUnit nueva se escribe y ejecuta antes del código de producción. Al comprobar el fallo real se registra un commit `TDD-TEST` en la rama de trabajo, distinguiendo explícitamente fallo de aserción, error de compilación por API todavía ausente y error de entorno (que no constituye RED TDD). No se fuerzan fallos artificiales si la regla existente ya satisface el caso.
4. **GREEN mínimo:** Tras el RED genuino se introduce únicamente el código mínimo para pasar la prueba y mantener la regresión en verde, registrándolo inmediatamente con `TDD-FEAT` tras ejecutar JUnit/Maven.
5. **REFACTOR:** Solo se realiza cuando existe una mejora real de diseño (por ejemplo, trasladar reglas al dominio o eliminar duplicidades), comprobando regresión GREEN antes y después en un único commit `TDD-REFACTOR`, sin modificar el comportamiento externo ni crear refactorizaciones artificiales.
6. **ATDD exterior:** Se redacta primero el escenario Gherkin en inglés y se ejecuta Cucumber para registrar su estado inicial (`undefined` o `pending`) como `ATDD-TEST`. Tras completar los pasos `Given/When/Then` con comprobaciones reales y verificar la aceptación y la regresión en GREEN (y en GitHub Actions), se registra `ATDD-FEAT`.
7. **Conservación y auditoría:** No se aplica `squash`, `rebase -i`, `amend` ni `push --force` sobre los commits auditados. Cada etapa se integra mediante Pull Request con *merge commit* estándar una vez en GREEN. La trazabilidad se verifica mediante `git log --oneline --decorate -- P4/`, `git show HASH_REAL`, `git diff HASH_A HASH_B -- P4/` y los artefactos/ejecuciones de GitHub Actions (`surefire-reports` y `jacoco`).
8. **Excepciones a la política:** El commit [`832f28a`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/832f28a) se registró directamente sobre `main` tras el merge `9d2b960` porque el job de SonarQube solo corre en `push` a `main`, evitando reescribir el merge. Además, en `BDD-05d`, `BDD-05b`, `BDD-05` y `BDD-04` no se añadió un commit `ATDD-FEAT` independiente porque el *glue* genérico de `BDD-05a`/`BDD-05c` ya automatizaba los pasos y pasaron a GREEN directamente con su `TDD-FEAT`.

**Ejemplo real explicado (`BDD-05b` en HU-02):** [`563ec8a`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/563ec8a) (`ATDD-TEST`) especifica el desajuste de suma en Gherkin y registra el fallo funcional inicial en Cucumber; [`9719b8d`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/9719b8d) (`TDD-TEST`) introduce el RED auténtico en JUnit exigiendo `EXERCISE_DURATION_MISMATCH`; [`e6dac2d`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/e6dac2d) (`TDD-FEAT`) implementa la validación mínima dejando en GREEN JUnit y Cucumber; y [`fe70501`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/fe70501) (`TDD-REFACTOR`) traslada la validación estructural al dominio (`TrainingProposal`) conservando intacta la regresión.

**Ejemplos de la nomenclatura:**

```text
ATDD-TEST HU-02 BDD-05b: especificar suma incorrecta de ejercicios
TDD-TEST HU-02 BDD-05b: exigir coherencia de duraciones
TDD-FEAT HU-02 BDD-05b: validar suma de ejercicios
TDD-REFACTOR HU-02 BDD-05a+BDD-05b: ubicar la regla en el dominio
ATDD-FEAT HU-02 BDD-05b: verificar rechazo y ausencia de registro
```

Los commits se realizan **tras ejecutar la prueba y antes de cambiar de fase**. Un `undefined/pending` es evidencia ATDD inicial, no RED de lógica; una prueba ya verde no se fuerza a fallar. En REFACTOR se pueden actualizar juntos código y pruebas cuando evolucione un contrato interno, preservando los resultados pactados.

## 4. Reglas de negocio y especificación ATDD

| Regla | HU | Escenario BDD y feature | Datos representativos/límites | Resultado observable acordado | Estado |
|---|---|---|---|---|---|
| CA-01.1 (ajuste a sesión) | HU-01 | `BDD-01a` — [`hu01-register-proposal.feature` (L3)](src/test/resources/features/hu01-register-proposal.feature#L3) | `DOJO-01`, `SES-001` (60 min, `BEGINNER`), `PROP-001` = 45 min | Aceptada y recuperable con `(DOJO-01, SES-001)` y 45 min | GREEN |
| CA-01.1 (límites admitidos) | HU-01 | `BDD-01b`, `BDD-01c`, `BDD-01d` — [`hu01-register-proposal.feature` (L9)](src/test/resources/features/hu01-register-proposal.feature#L9) | `PROP-004` = 59 min, `PROP-005` = 60 min, `PROP-006` = 1 min | Aceptadas y recuperables con `(DOJO-01, SES-001)` | GREEN |
| CA-01.2 (exceso de duración) | HU-01 | `BDD-02`, `BDD-02b` — [`hu01-register-proposal.feature` (L21)](src/test/resources/features/hu01-register-proposal.feature#L21) | `PROP-002` = 75 min, `PROP-007` = 61 min | Rechazada `PROPOSAL_EXCEEDS_AVAILABLE_DURATION`; no almacenada | GREEN |
| CA-01.3 (duración no positiva) | HU-01 | `BDD-03` — [`hu01-register-proposal.feature` (L32)](src/test/resources/features/hu01-register-proposal.feature#L32) | `PROP-003` = 0 min (negativa en JUnit) | Rechazada `INVALID_PROPOSAL_DURATION`; no almacenada | GREEN |
| CA-02.1 (propuesta mixta válida) | HU-02 | `BDD-05a` — [`hu02-proposal-exercises.feature` (L3)](src/test/resources/features/hu02-proposal-exercises.feature#L3) | `PROP-MIX-005A` = 45 min (`TECHNICAL` 25 min `BO` + `PHYSICAL` 20 min `LOW`) | Aceptada y recuperable con `(DOJO-01, SES-001)` y 2 ejercicios | GREEN |
| CA-02.1 (lista no vacía) | HU-02 | `BDD-05c` — [`hu02-proposal-exercises.feature` (L12)](src/test/resources/features/hu02-proposal-exercises.feature#L12) | `PROP-MIX-005C` = 45 min, 0 ejercicios | Rechazada `EXERCISES_REQUIRED`; no almacenada | GREEN |
| CA-02.1a (duración individual > 0) | HU-02 | `BDD-05d` — [`hu02-proposal-exercises.feature` (L18)](src/test/resources/features/hu02-proposal-exercises.feature#L18) | `PROP-MIX-005D` = 45 min (`TECHNICAL` 0 min `BO` + `PHYSICAL` 45 min `LOW`; negativa en JUnit) | Rechazada `INVALID_EXERCISE_DURATION`; no almacenada | GREEN |
| CA-02.1b (suma de duraciones) | HU-02 | `BDD-05b` — [`hu02-proposal-exercises.feature` (L27)](src/test/resources/features/hu02-proposal-exercises.feature#L27) | `PROP-MIX-005B` = 50 min frente a 25 + 20 = 45 min | Rechazada `EXERCISE_DURATION_MISMATCH`; no almacenada | GREEN |
| CA-02.3 (intensidad por nivel) | HU-02 | `BDD-05` — [`hu02-proposal-exercises.feature` (L36)](src/test/resources/features/hu02-proposal-exercises.feature#L36) | `PROP-FIS-005` = 45 min (`PHYSICAL` `HIGH` en `BEGINNER`; matriz 3×3 en JUnit) | Rechazada `INTENSITY_NOT_ALLOWED`; no almacenada | GREEN |
| CA-02.2 (armas disponibles) | HU-02 | `BDD-04` — [`hu02-proposal-exercises.feature` (L44)](src/test/resources/features/hu02-proposal-exercises.feature#L44) | `PROP-TEC-004` = 45 min (`TECHNICAL` `NUNCHAKU` ausente en `DOJO-01`) | Rechazada `REQUIRED_WEAPON_UNAVAILABLE`; no almacenada | GREEN |
| [RG-...] | [HU-03] | [ruta + línea o enlace] | [...] | [...] | PENDING |

**Acuerdos y dudas:** En HU-01 y HU-02 se aplican los códigos y precedencia **CA-02.1c** del contrato `02-aceptacion.md` sin modificaciones. Se emplearon dos `Scenario Outline` en HU-01 para agrupar valores límite equivalentes (`BDD-01b/01c/01d` y `BDD-02/02b`), manteniendo `Scenario` individuales para `BDD-01a`, `BDD-03` y cada escenario con `DataTable` de HU-02. [añadir notas de HU-03 cuando proceda].

## 5. Auditoría del escenario intermedio de cada participante

**Alumno 1:** seleccionar un escenario significativo de HU-02. **Alumno 2:** seleccionar uno de HU-03, preferentemente BDD-13d, que exige introducir una nueva regla de dominio; ninguno presenta únicamente el laboratorio guiado ni una variante que ya pase sin desarrollo. Cada persona debe aportar commits y vídeo verificables de su etapa. Se evaluará con vídeo individual y commits auténticos.

### Participante A — Pablo Meroño Herranz (`@Pablomh05`)

- **HU, escenario y regla:** [...]
- **Por qué es intermedio y significativo:** [regla nueva, colaboración o cambio de diseño].
- **Vídeo individual:** [URL externa, máximo 6–7 min].
- **Rama, PR y revisión:** [...]

| Hito | Commit/URL permanente | Test o archivo | Ejecución y resultado observable | Minuto del vídeo |
|---|---|---|---|---|
| ATDD-TEST: feature + Cucumber inicial | [...] | [...] | [pending / undefined / RED real; indicar cuál] | [...] |
| TDD-TEST: primer JUnit RED | [...] | [...] | [fallo de aserción / API todavía inexistente; no confundir con infraestructura] | [...] |
| TDD-FEAT: GREEN mínimo | [...] | [...] | [test y regresión; resultado] | [...] |
| TDD-TEST / TDD-FEAT: segundo microciclo, si existe | [...] | [...] | [...] | [...] |
| TDD-REFACTOR (si hubo) o decisión de no realizarla | [...] | [...] | [comportamiento conservado] | [...] |
| Pruebas de clase, contrato, colaboración | [...] | [...] | [regla protegida] | [...] |
| ATDD-FEAT: Cucumber final y regresión | [...] | [...] | [todos los Then reales + nº de pruebas] | [...] |
| CI final | [...] | [...] | [URL de Actions] | [...] |

**Qué hizo emerger el diseño:** [relacionar el test con la clase/interfaz/regla de dominio. Explicar un doble si aparece y sus límites].

## 6. UML: evolución real y decisiones OO

**Fuente de los diagramas:** Archivos Mermaid `classDiagram` en `P4/docs/uml/`.

| Corte UML | Ruta del diagrama | Hash real del estado representado | Nuevas clases y relaciones relevantes | Test/escenario que motivó el cambio |
|---|---|---|---|---|
| Tras HU-01 | [`P4/docs/uml/hu01.md`](docs/uml/hu01.md) | [`653ece7`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/653ece7) (commit UML: `cc967c3`) | `TrainingProposal` (con `fitsIn`), `RejectionReason`, `TrainingProposalRepository`, `InMemoryTrainingProposalRepository`, `RegisterTrainingProposalUseCase` y `RegistrationResult`. | `BDD-01a`–`BDD-03` y refactor `653ece7` delegando el ajuste de duración al dominio. |
| Tras HU-02 | [`P4/docs/uml/hu02.md`](docs/uml/hu02.md) | [`fb88358`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/fb88358) (commit UML: `31d0ea9`; sin cambios estructurales en `832f28a`) | Interfaz `Exercise`, `TechnicalExercise`, `PhysicalExercise`, `PhysicalIntensity`, composición `TrainingProposal *-- 0..* Exercise`, `Dojo.hasAllWeapons` y `TrainingProposal.validateDetailedFor`. | `BDD-05a`–`BDD-05d`, `BDD-05`, `BDD-04` y refactors `fe70501` y `fb88358`. |
| Tras HU-03 | [enlace] | [...] | [...] | [...] |

**Cambio explicado en el vídeo:** [diagrama antes, diagrama después, hashes, responsabilidad trasladada, razón de la relación UML, pruebas de protección].

**Decisiones sobre herencia/composición:** `Exercise` define el contrato polimórfico con métodos por defecto (`isIntensityAllowedFor` y `areWeaponsAvailableIn`) implementado por los *records* inmutables `TechnicalExercise` y `PhysicalExercise`, evitando `instanceof` en `TrainingProposal` (verificado en `ExerciseTest`). `TrainingProposal` compone `List<Exercise>` (`0..*`) conservando el constructor de 4 parámetros de HU-01. [completar con la decisión de composición de `CombinedExercise` tras HU-03].

## 7. Dobles de prueba y colaboración

| Dependencia | Puerto / límite | Prueba y objetivo | Doble usado (stub / mock / fake) | Qué garantiza / qué NO demuestra | Test/commit |
|---|---|---|---|---|---|
| Persistencia de propuestas | `TrainingProposalRepository` | Aceptación Cucumber y recuperación en `RegisterTrainingProposalUseCaseTest` / `RegisterDetailedTrainingProposalUseCaseTest`: verificar almacenamiento íntegro con `(dojoId, sessionId)` y ausencia de registro en rechazos. | **Fake** (`InMemoryTrainingProposalRepository`) | Garantiza estado observable en memoria y recuperación real por ID; NO demuestra persistencia real en BD ni protocolo exacto de invocaciones. | [`94b211f`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/94b211f), [`36a6c58`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/36a6c58) |
| Persistencia de propuestas | `TrainingProposalRepository` | Verificación de colaboración en `RegisterTrainingProposalUseCaseTest` (`save` en aceptación y `never().save(any())` en rechazo). | **Mock** (Mockito) | Garantiza la interacción exacta con el puerto; NO verifica el almacenamiento ni la recuperación posterior. | [`653ece7`](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/commit/653ece7) |
| Catálogo de dojos | `DojoRepository` | Pruebas de aplicación y aceptación sobre `DOJO-01` y `SES-001`. | **Fake** (`InMemoryDojoRepository` del proyecto base) | Garantiza el catálogo precargado del contrato; NO sustituye integración con fuentes externas. | Base (`f9bc9ea`) |
| Proveedor IA | [...] | [...] | [...] | [...] | [...] |
| Otra, si procede | [...] | [...] | [...] | [...] | [...] |

**Aceptación integrada:** [qué pruebas usan reglas reales de dominio, dónde se verifica que una propuesta rechazada NO se guarda y qué colaboración se observa]. No confundir la verificación de `save(...)` con la recuperación en memoria.

## 8. Ejecución y evaluación de calidad final

**Cómo reproducir la entrega**, desde raíz del repositorio:

```bash
mvn -f P4/pom.xml clean verify
mvn -f P4/pom.xml test -Dtest=Hu01AcceptanceSuiteTest
```

En Eclipse: *Run As → JUnit Test* sobre cada clase de test o `Hu01AcceptanceSuiteTest`, o *Run As → Maven build...* con goal `clean verify` sobre `P4/`.

| Métrica / resultado | Valor real y alcance | Fuente, fecha, commit | Interpretación crítica / riesgo | Decisión / cambio y reevaluación |
|---|---|---|---|---|
| JUnit: ejecutados, errores, omitidos | [...] | [Surefire/Actions] | [...] | [...] |
| Cucumber: escenarios ejecutados, fallos y pending | [...] | [reporte/Actions] | [...] | [...] |
| JaCoCo líneas / ramas (código nuevo y total, si distinguible) | [...] | [reporte y alcance] | [...] | [...] |
| Quality Gate CalSo | [...] | [SonarQube URL/fecha] | [...] | [...] |
| Bugs / vulnerabilidades / smells significativos | [...] | [regla, clase, severidad] | [...] | [...] |
| Duplicación / complejidad / mantenibilidad | [...] | [informe y alcance] | [...] | [...] |
| Hallazgo analizado antes y después | **Antes (`9d2b960`, [Actions #6 — Failed](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/actions/runs/47099386809)):** Quality Gate **Failed** por 2 *code smells* en código nuevo: literal `"Training session is required"` duplicado 3 veces en `TrainingProposal.java:34` (Critical/High) y lambda de `assertThrows` con dos invocaciones en `ExerciseTest.java:32` (Major/Medium). **Después (`832f28a`, [Actions #7 — Success](https://github.com/Pablomh05/P_CalSo_2026_Pablomh/actions/runs/47101302409)):** Quality Gate **Passed**, **0** New Issues (bajo `Sonar way`). | `9d2b960` vs `832f28a` · 2026-12-03 | Aunque las 88 pruebas pasaban con 97,7 % de cobertura en código nuevo, el primer *smell* dificultaba mantener mensajes coherentes y el segundo podía ocultar qué llamada lanzaba la excepción en el test. | Extraída constante `TRAINING_SESSION_REQUIRED` en `TrainingProposal` y variable local `weaponsWithNull` fuera de la lambda en `ExerciseTest`; regresión de 88 pruebas y Quality Gate verificados en verde. |

**Análisis final (150–250 palabras):** [escoger uno o dos resultados realmente significativos, por qué importan, qué se hizo o por qué no se modificó, resultado de regresión; reconocer que cobertura alta o Quality Gate verde no garantizan ausencia de errores. No inventar métricas no disponibles].

## 9. Evidencias y comprobación de entrega

- [ ] Enlaces de vídeo **individual** accesibles, con escenario, voz en tiempo real sincronizada con la interacción, pantalla/cursor legibles y duración máxima.
- [x] Política de commits y técnica de auditoría descritas.
- [ ] Regresión final con tests JUnit y escenarios Cucumber reales; ningún Then vacío ni PENDING final.
- [ ] Tres versiones UML fieles a commits históricos y decisiones justificados.
- [ ] Documentación del uso de stubs/mocks/fakes y pruebas integradas.
- [ ] CI, JaCoCo y SonarQube enlazados y analizados críticamente.
- [ ] Incidencias, limitaciones y pendientes declarados.

**Nota:** no se valorará la cantidad de commits ni el número de clases por sí mismos; se evaluará la técnica, su aplicación reproducible, la calidad de las pruebas, la evolución del diseño y el análisis fundamentado de la calidad.
