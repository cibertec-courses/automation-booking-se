# Automation Booking – Serenity BDD + Screenplay

Proyecto de automatización de pruebas E2E (de punta a punta) para la web de reservas del hotel **Shady Meadows B&B**:
<https://automationintesting.online/>

Las pruebas se escriben en lenguaje natural con **Cucumber (Gherkin)**, se implementan con el patrón **Screenplay** de **Serenity BDD** y se ejecutan en **Chrome** con Selenium WebDriver. Al terminar, Serenity genera un reporte HTML con cada paso y sus capturas de pantalla.

---

## Contenido

1. [Tecnologías](#tecnologías)
2. [Requisitos previos](#requisitos-previos)
3. [Cómo ejecutar las pruebas](#cómo-ejecutar-las-pruebas)
4. [Reportes](#reportes)
5. [Estructura del proyecto](#estructura-del-proyecto)
6. [El patrón Screenplay en este proyecto](#el-patrón-screenplay-en-este-proyecto)
7. [Funcionalidades automatizadas](#funcionalidades-automatizadas)
8. [Tags disponibles](#tags-disponibles)
9. [Configuración](#configuración)
10. [Cómo agregar un nuevo escenario](#cómo-agregar-un-nuevo-escenario)
11. [Problemas comunes y soluciones](#problemas-comunes-y-soluciones)

---

## Tecnologías

| Herramienta                     | Versión | Para qué se usa                                        |
|---------------------------------|---------|--------------------------------------------------------|
| Java                            | 21      | Lenguaje del proyecto                                  |
| Maven                           | 3.9+    | Compilar, gestionar dependencias y ejecutar las pruebas |
| Serenity BDD                    | 5.4.2   | Framework de automatización, Screenplay y reportes     |
| Cucumber                        | 8.0.4   | Escenarios en Gherkin (Given / When / Then)            |
| JUnit Platform (JUnit 6)        | 6.1.3   | Motor que lanza la suite de Cucumber                   |
| Maven Failsafe                  | 3.5.4   | Ejecuta las pruebas en la fase `integration-test`      |
| Selenium WebDriver (vía Serenity) | –     | Controla el navegador Chrome                           |

---

## Requisitos previos

- **JDK 21** instalado y configurado en `JAVA_HOME`.
  Compruébalo con: `java -version`
- **Maven 3.9 o superior** disponible en el `PATH`.
  Compruébalo con: `mvn -v`
  (Si no tienes Maven instalado, puedes ejecutar el proyecto desde IntelliJ IDEA, que trae Maven integrado.)
- **Google Chrome** instalado. No hace falta descargar `chromedriver`: Selenium lo gestiona automáticamente.
- Conexión a internet (las pruebas usan la web pública de demostración).

---

## Cómo ejecutar las pruebas

Todos los comandos se ejecutan desde la raíz del proyecto (donde está el `pom.xml`).

### Ejecutar todas las pruebas

```bash
mvn clean verify
```

### Ejecutar solo un grupo de escenarios (por tag)

**Forma recomendada**, filtrando por grupos de JUnit:

```bash
mvn clean verify -Dgroups=reserva
```

> El tag se escribe **sin `@`**. Con esta forma, los escenarios que no coinciden quedan fuera de la ejecución y no aparecen como "skipped".

Puedes combinar tags con `&` (y), `|` (o) y `!` (no):

```bash
mvn clean verify -Dgroups="reserva & !validaciones"
mvn clean verify -Dgroups="smoke | regression"
```

**Forma alternativa**, con el filtro propio de Cucumber:

```bash
mvn clean verify -Dcucumber.filter.tags=@reserva
mvn clean verify -Dcucumber.filter.tags="@reserva and not @validaciones"
```

> ⚠️ La propiedad es `cucumber.filter.tags`, **en plural**. Si escribes `cucumber.filter.tag`, Cucumber la ignora sin avisar y ejecuta **todas** las features.
> Con esta forma, los escenarios filtrados aparecen como **skipped**: Maven muestra un warning e IntelliJ un ícono amarillo, aunque no haya ningún fallo.

### Ejecutar en modo headless (sin abrir la ventana del navegador)

```bash
mvn clean verify -Dheadless.mode=true
```

### Ejecutar contra otro entorno

Los entornos están definidos en `serenity.conf` (`default`, `qa`, `local`):

```bash
mvn clean verify -Denvironment=local
```

### Desde IntelliJ IDEA

- Abre la ventana **Maven**, ve a *Lifecycle* y haz doble clic en `verify`. Para pasar parámetros (por ejemplo `-Dgroups=reserva`), crea una *Run Configuration* de Maven con el comando `clean verify -Dgroups=reserva`.
- Para lanzar un solo escenario, también puedes usar el botón ▶ junto al escenario en el archivo `.feature` (requiere el plugin de Cucumber for Java).

---

## Reportes

Al terminar `mvn clean verify`, Serenity genera el reporte en:

```
target/site/serenity/index.html
```

Ábrelo en el navegador. Incluye:

- Resumen de escenarios pasados, fallidos y con error.
- Detalle paso a paso de cada escenario, con **captura de pantalla después de cada paso** (`take.screenshots = AFTER_EACH_STEP`).
- La traza del error cuando algo falla.

Los resultados en formato JUnit (útiles para CI) quedan en `target/failsafe-reports/`.

---

## Estructura del proyecto

```
automation-booking-se
├── pom.xml
└── src/test
    ├── java/pe/edu/cibertec/booking
    │   ├── runners/            → Punto de entrada de la suite (CucumberTestSuite)
    │   ├── stepdefinitions/    → Traducen cada frase Gherkin a código Java
    │   │   ├── Hooks.java                  (prepara y cierra el "escenario" de actores)
    │   │   ├── ParameterDefinitions.java   (tipos propios: {actor}, {habitacion}, tablas → objetos)
    │   │   ├── ContactoStepDefinitions.java
    │   │   └── ReservaStepDefinitions.java
    │   ├── tasks/              → Acciones de negocio (abrir reserva, completar reserva, enviar mensaje…)
    │   ├── interactions/       → Acciones pequeñas y reutilizables (EscribirSiHayValor)
    │   ├── questions/          → Leen información de la pantalla para validarla
    │   ├── userinterfaces/     → Localizadores de los elementos de cada página (Targets)
    │   ├── models/             → Datos de prueba (Huesped, Estadia, Habitacion, Mensaje)
    │   └── utils/              → Constantes compartidas (ClavesMemoria)
    └── resources
        ├── features/           → Escenarios en Gherkin (.feature)
        ├── serenity.conf       → Navegador, timeouts, capturas y URLs por entorno
        ├── junit-platform.properties → Configuración de Cucumber (glue, plugins)
        ├── cucumber.properties
        └── simplelogger.properties   → Nivel de logs
```

### ¿Cómo se conecta todo?

1. **Failsafe** ejecuta `CucumberTestSuite` durante `mvn verify`.
2. La suite usa el motor `cucumber` y lee los `.feature` de `src/test/resources/features`.
3. Cucumber busca los pasos en el paquete `stepdefinitions` (configurado como `cucumber.glue`).
4. Cada paso usa al **actor** (por ejemplo Lucía) para ejecutar **Tasks** y validar con **Questions**.
5. El plugin `SerenityReporterParallel` registra todo y Serenity genera el reporte en `post-integration-test`.

---

## El patrón Screenplay en este proyecto

Screenplay modela las pruebas como **un actor que realiza tareas y hace preguntas**, en lugar de páginas con métodos. Así el código se lee casi como el escenario.

| Concepto        | Qué es                                                    | Ejemplo en el proyecto                         |
|-----------------|-----------------------------------------------------------|------------------------------------------------|
| **Actor**       | Quien usa el sistema                                      | `Lucia`, `Juan` (creados con `{actor}`)         |
| **Task**        | Algo que el actor quiere lograr (varios pasos juntos)     | `AbrirReserva`, `CompletarReserva`, `EnviarMensaje` |
| **Interaction** | Acción mínima y reutilizable                              | `EscribirSiHayValor` (escribe solo si hay texto) |
| **Question**    | Lo que el actor consulta en pantalla                      | `ElTotalAPagar`, `LasFechasConfirmadas`        |
| **Target**      | Localizador de un elemento                                | `PaginaReserva.NOMBRE`, `PaginaReserva.TOTAL`  |
| **Memoria**     | Datos que el actor recuerda entre pasos                   | `actor.remember(ClavesMemoria.ESTADIA, …)`     |

Ejemplo real de un paso:

```java
@When("completa la reserva con los siguientes datos")
public void completaLaReserva(@Transpose Huesped huesped) {
    theActorInTheSpotlight().attemptsTo(
            CompletarReserva.conLosDatos(huesped)
    );
}
```

### Detalles útiles

- **`{actor}`**: cualquier nombre en el paso (por ejemplo "que **Lucia** quiere…") crea o recupera un actor con ese nombre (`OnStage.theActorCalled`).
- **`{habitacion}`**: acepta `Single`, `Double` o `Suite` y lo convierte al enum `Habitacion` (con su `id` en la web: 1, 2, 3).
- **Tablas de datos**: con `@Transpose` y los `@DataTableType`, una tabla vertical se convierte directamente en un objeto `Huesped` o `Mensaje`. Una celda vacía se convierte en `""`, y `EscribirSiHayValor` no escribe nada en ese campo (así se prueba que el sistema detecte el campo vacío).
- **Fechas aleatorias**: `Estadia.aleatoriaDe(noches)` elige un check-in entre 180 y 720 días en el futuro. Así cada ejecución reserva fechas distintas y no choca con reservas anteriores en la web de demo.
- **Hooks**: antes de cada escenario se prepara el escenario de actores (`OnStage.setTheStage(new OnlineCast())`) y al final se cierra (`drawTheCurtain`), lo que también cierra el navegador.

---

## Funcionalidades automatizadas

### 1. Formulario de contacto (`contacto.feature`, tag `@contacto`)

- **Enviar un mensaje con datos válidos**: verifica el mensaje de agradecimiento y el asunto confirmado.
- **Validaciones** (Scenario Outline): teléfono corto, asunto corto, mensaje corto y nombre vacío. En cada caso verifica el mensaje de error correspondiente.

### 2. Reserva de habitaciones (`reserva.feature`, tag `@reserva`)

- **Reservar una habitación con datos válidos**: abre la reserva, completa los datos del huésped y verifica el título *"Booking Confirmed"* y las fechas de la estadía (`aaaa-mm-dd - aaaa-mm-dd`).
- **Cálculo del total** (Scenario Outline): comprueba el total a pagar para Single, Double y Suite según el número de noches.
- **Validaciones** (Scenario Outline): nombre corto, apellido vacío, correo inválido y teléfono corto.

> **Nota:** las reservas válidas se crean **de verdad** en la web de demostración. Es un entorno público que se reinicia periódicamente, pero tenlo en cuenta si cambias las fechas o el entorno.

---

## Tags disponibles

| Tag               | Significado                                   |
|-------------------|-----------------------------------------------|
| `@contacto`       | Toda la feature del formulario de contacto    |
| `@reserva`        | Toda la feature de reservas                   |
| `@smoke`          | Pruebas rápidas de los flujos principales     |
| `@regression`     | Suite de regresión                            |
| `@validaciones`   | Escenarios de validación de campos            |
| `@limpiar-reserva`| Marca el escenario que crea una reserva real (todavía no tiene un hook asociado) |

> ⚠️ Revisa la escritura de los tags de regresión: hoy `contacto.feature` usa `@regresion`, y `reserva.feature` usa `@regression` y `@regresseion`. Unifícalos (por ejemplo, todos como `@regression`) para que `-Dgroups=regression` incluya todos los escenarios.

---

## Configuración

### `serenity.conf`

| Clave                                  | Valor actual            | Descripción                                   |
|----------------------------------------|-------------------------|-----------------------------------------------|
| `webdriver.driver`                     | `chrome`                | Navegador usado                               |
| `headless.mode`                        | `false`                 | `true` para no abrir la ventana               |
| `serenity.take.screenshots`            | `AFTER_EACH_STEP`       | Captura después de cada paso                  |
| `webdriver.timeouts.implicitlywait`    | `2000` ms               | Espera implícita al buscar elementos          |
| `webdriver.wait.for.timeout`           | `10000` ms              | Espera máxima de las esperas explícitas       |
| `environments.default.webdriver.base.url` | `https://automationintesting.online/` | URL base               |
| `home.page` / `reservation.page`       | derivadas de la base    | Páginas usadas por las Tasks                  |

Cualquier valor se puede sobrescribir desde la línea de comandos con `-Dclave=valor`.

### `junit-platform.properties`

```properties
cucumber.glue=pe.edu.cibertec.booking.stepdefinitions
cucumber.plugin=pretty,net.serenitybdd.cucumber.core.plugin.SerenityReporterParallel
cucumber.snippet-type=camelcase
```

---

## Cómo agregar un nuevo escenario

1. **Escribe el escenario** en un `.feature` dentro de `src/test/resources/features/` y ponle tags.
2. **Ejecuta** las pruebas: Cucumber te indicará los pasos que no tienen implementación y te sugerirá el método.
3. **Mapea los elementos** nuevos como `Target` en la clase de `userinterfaces/` que corresponda.
4. **Crea la Task** (o reutiliza una) en `tasks/` con las acciones de negocio.
5. **Crea la Question** en `questions/` si necesitas leer algo de la pantalla.
6. **Implementa el paso** en `stepdefinitions/` usando el actor:
   `theActorInTheSpotlight().attemptsTo(...)` y `Ensure.that(...)`.
7. Todo escenario debe empezar con un `Given` que presente al actor (o tener un `Background`). Si no, `theActorInTheSpotlight()` falla con `NullPointerException`.

---

## Problemas comunes y soluciones

| Síntoma | Causa | Solución |
|---------|-------|----------|
| Se ejecutan **todas** las features aunque filtré por tag | Escribiste `-Dcucumber.filter.tag` (sin "s") | Usa `-Dcucumber.filter.tags=@tag` o, mejor, `-Dgroups=tag` |
| Aparecen tests **Skipped** e IntelliJ muestra ⚠️ | `cucumber.filter.tags` marca como skipped los escenarios filtrados | Usa `-Dgroups=tag` |
| `NullPointerException` en `theActorInTheSpotlight()` | El escenario no tiene un `Given` que cree al actor | Agrega un `Given que <Nombre> …` o un `Background` |
| `No enum constant ...Habitacion.single` | Se convertía el texto a minúsculas y el enum está en mayúsculas | `Habitacion.valueOf(tipo.toUpperCase(Locale.ROOT))` |
| `no matching element found` aunque el elemento **sí** se ve en pantalla | Serenity interpreta como **XPath** cualquier selector que sea XPath válido. `input[name='x']` es XPath válido pero significa otra cosa (un hijo `<name>`) | Usa XPath explícito (`//input[@name='x']`), un id (`#x`) o el prefijo `css:` |
| Falla la comparación de fechas de la confirmación | El formato esperado no coincide con el de la web | La web muestra `aaaa-mm-dd - aaaa-mm-dd` (ver `Estadia.comoTextoDeConfirmacion`) |
| `WARNING: Unable to find an exact match for CDP version …` | Tu Chrome es más nuevo que la versión de Selenium | Es solo informativo, no afecta las pruebas |
| `mvn: command not found` | Maven no está en el `PATH` | Instala Maven o ejecuta desde IntelliJ |
