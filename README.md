# Club Deportivo Séneca · Proyecto 3 (interfaz gráfica)

Aplicación de escritorio en **Java Swing** para administrar el club: reservas de instalaciones, equipos y academias, tienda y cafetería, turnos de empleados, competencias, entrenamientos, torneos internos y gráficas de estadísticas.

Este documento explica **cómo ejecutarla, qué se ve en cada pantalla y cómo está organizado el código**, sin necesidad de leer el enunciado ni usar la consola de las entregas anteriores.

> **Resumen en una línea:** se ejecuta `interfaz.VentanaLogin`; según el usuario con el que se entre se abre una de cuatro ventanas (Socio, Empleado, Entrenador, Administrador); cada botón llama a un *Gestor* que aplica las reglas y guarda en `datos/*.json`.

---

## 1. Cómo ejecutarla (3 pasos)

**Requisitos:** un JDK reciente (el proyecto se desarrolló con JDK 26) y Eclipse (el proyecto ya trae `.classpath` y `.project`). Ninguna instalación extra: la librería `org.json` está en `lib/json-20240303.jar`.

1. **Importar:** Eclipse → *File → Import → Existing Projects into Workspace* → carpeta `Entrega única`.
2. **Ejecutar:** clic derecho sobre `src/interfaz/VentanaLogin.java` → *Run As → Java Application*.
3. **Entrar** con cualquier usuario de la tabla de la sección 2.

> ⚠️ La aplicación lee y guarda en la carpeta relativa `datos/`. Debe ejecutarse **desde la raíz del proyecto** (Eclipse lo hace por defecto). Si aparece *"No se pudieron cargar los datos"*, la carpeta de trabajo no es la raíz.

Todo lo que se haga en la aplicación **se guarda en `datos/` automáticamente** (no hay botón «guardar»). Para volver a los datos originales: `git checkout -- datos/`.

---

## 2. Usuarios de prueba

| Rol (ventana que abre) | Login | Contraseña | Qué sirve para probar |
|---|---|---|---|
| **Administrador** | `admin` | `1234` | Torneos, historiales, ventas, ranking, turnos, inventario, gráficas, equipos |
| **Entrenador** | `entrenador1` · `entrenador2` · `entrenador3` | `1` | `entrenador1` dirige **Leones** (Fútbol); `entrenador2` dirige **Pumas** (Baloncesto) |
| **Empleado** | `empleado1` | `1` | Turnos, sugerencias, tienda con descuento |
| **Fisioterapeuta** (ventana de Empleado) | `fisio1` | `1` | Igual que empleado |
| **Socio** | `ana` · `beto` · `cami` | `123` | Padel: ana **Principiante**, cami **Intermedio**, beto **Avanzado**. ana tiene 2380 puntos de fidelidad |
| **Socio** | `jugador1` … `jugador14` | `1` | jugador1–8 son de Leones; jugador9–13 de Pumas; jugador14 no tiene equipo |

La pantalla de login da **3 intentos**; después de fallar los tres muestra *«Demasiados intentos fallidos»*.

---

## 3. Flujo general

```mermaid
flowchart LR
    A[VentanaLogin<br/>login + contraseña] -->|Club.autenticar| B{Tipo de usuario}
    B -->|Socio| S[VentanaSocio]
    B -->|Empleado / Fisioterapeuta| E[VentanaEmpleado]
    B -->|Entrenador| T[VentanaEntrenador]
    B -->|Administrador| D[VentanaAdministrador]
    S & E & T & D --> V[VentanaBase<br/>menú lateral + contenido]
    V --> P[Un Panel por sección]
    P -->|botón| G[Gestor del área]
    G -->|reglas de negocio| M[(Modelo: logica)]
    G -->|guardar| R[(datos/*.json)]
```

Todas las ventanas **heredan de `VentanaBase`**: a la izquierda un menú con las secciones y a la derecha el panel de la sección elegida. Cerrar sesión vuelve al login.

### Qué pasa cuando se oprime un botón

```mermaid
sequenceDiagram
    actor U as Usuario
    participant P as Panel (interfaz)
    participant F as Formulario (diálogo)
    participant G as Gestor (controlador)
    participant R as Repositorio JSON
    U->>P: clic en «Crear equipo», «Comprar», «Inscribirme»…
    P->>F: pide los datos (campos, listas)
    F-->>P: valores escritos
    P->>G: llama al método del gestor
    alt alguna regla falla
        G-->>P: Exception con mensaje claro
        P-->>U: ventana de error (Mensajes.error)
    else todo bien
        G->>R: guarda los archivos JSON afectados
        G-->>P: resultado
        P-->>U: mensaje de éxito y tabla actualizada
    end
```

**Regla de oro del diseño:** los paneles **no validan nada**. Toda regla de negocio vive en los gestores y en el modelo; el panel solo pide datos, llama al gestor y muestra el resultado o el error.

---

## 4. Qué se puede hacer en cada ventana

### Socio (`VentanaSocio`)

| Sección | Para qué sirve |
|---|---|
| Mi perfil | Ver mis datos, puntos de fidelidad, descuento y mis bonos |
| Reservas | Reservar una instalación (fecha, hora inicio y fin, modalidad). Padel solo admite *Dobles* |
| Equipos y academias | Ver equipos y academias; inscribirme en un equipo (posición y camiseta) o en una academia (nivel) |
| Partidos de práctica | Programar un partido de práctica, registrar su resultado y estadísticas |
| Tienda | Comprar artículos (tienda) **o** productos de la cafetería, con propina, puntos y bonos |
| Mi desempeño | Mis asistencias a entrenamientos y mis estadísticas en partidos |
| Torneos | Ver torneos, inscribirme (sencillos o dobles con pareja) o salirme |

### Empleado y Fisioterapeuta (`VentanaEmpleado`)

Mi perfil (y **compartir mi código** de descuento) · Turnos (ver y **solicitar cambio**) · Sugerencias (**proponer un producto**) · Tienda · Torneos (inscribirse como participante).

### Entrenador (`VentanaEntrenador`)

Todo lo del empleado, más:

| Sección | Para qué sirve |
|---|---|
| Competencias | Inscribir su equipo con una nómina, programar partidos, **convocar** la alineación, registrar resultados y estadísticas |
| Entrenamiento | Crear sesiones de entrenamiento y registrar la asistencia de cada jugador |
| Gráficas | Resultados del equipo, estadística por jugador y asistencia por semana |

### Administrador (`VentanaAdministrador`)

| Sección | Para qué sirve |
|---|---|
| Torneos | Crear torneos (de conjunto o de disciplina individual), inscribir externos, **iniciar**, registrar resultados y **finalizar** |
| Historiales | Reservas, partidos y sesiones de todo el club |
| Ventas | Consultar las ventas del club |
| Ranking | Ranking de socios por disciplina |
| Turnos | Asignar turnos; aprobar o rechazar solicitudes de cambio |
| Inventario | Reponer, mover artículos y aprobar o rechazar las sugerencias de productos |
| Gráficas | Las del entrenador, más resultados de jugador y ventas por día (filtrables por rubro y fechas) |
| Equipos | Crear o eliminar equipos, agregar o quitar jugadores y registrar socios nuevos |

---

## 5. Recorridos para probar rápido

| Quiero ver… | Entrar como | Camino | Resultado esperado |
|---|---|---|---|
| Un descuento | `entrenador1` / `1` | Tienda → Comprar → «Raqueta» ×1 → Comprar | Total 101.150 y línea *«Descuento aplicado»* |
| Una regla que rechaza | `ana` / `123` | Tienda → Comprar → «Gorra» + «Agua» | Error: no se mezclan tienda y cafetería |
| Redimir puntos | `ana` / `123` | Tienda → Comprar → «Gorra» ×1, puntos `1000` | Total 46.410 |
| Reservar | `ana` / `123` | Reservas → Cancha Padel 1 → `2027-01-15`, `10:00`–`11:00`, Dobles | Reserva creada; repetirla da error de disponibilidad |
| Ciclo de un torneo | `ana`, luego `admin` / `1234` | ana: Torneos → torneo 1 → *Inscribirme*. admin: Torneos → torneo 1 → *Inscribir externo* (Juan, doc 111, Externo) → *Iniciar* → *Registrar resultado* 6–3 → *Finalizar* | Estado Abierto → En curso → Finalizado |
| Error de nivel | `beto` / `123` | Torneos → torneo 1 → Inscribirme | «no cumple el nivel» |
| Torneo de dobles | `admin`, luego `cami` / `123` | admin crea torneo Padel · Intermedio · Dobles. cami: *Inscribirme en dobles* con pareja `jugador1` | Pareja inscrita |
| Una nómina | `entrenador1` / `1` | Competencias → «ASCUN» → Inscribir equipo → Leones + `jugador1`…`jugador7` | Inscrito (la nómina mínima es 7) |
| Un cambio de turno | `admin` / `1234` | Turnos → aprobar la solicitud de `entrenador2`; luego la de `entrenador1` | La primera se aprueba; la segunda se rechaza sola (mínimo 2 entrenadores por franja) |
| Gráficas | `entrenador1` / `1` | Gráficas → «Resultados de equipo» → Leones → Generar | Pastel: 4 ganados · 2 empatados · 2 perdidos |

---

## 6. Cómo está organizado el código

```
Entrega única/
├── src/
│   ├── interfaz/       Swing: ventanas, paneles, formularios y gráficas (Java2D)
│   ├── controlador/    Club + un Gestor por área (aquí viven las reglas)
│   ├── logica/         Modelo: usuarios, deportes, tienda, torneos
│   ├── persistencia/   RepositorioDatos (interfaz) y RepositorioJSON
│   └── consola/        Versión de consola de las entregas 1 y 2 (ver nota abajo)
├── test/pruebas/       Pruebas JUnit 5 (una por historia de usuario y criterio)
├── datos/              Datos que lee y guarda la aplicación (11 archivos JSON)
├── datos_prueba/       Juego de datos de entregas anteriores (la aplicación no lo usa)
├── lib/                json-20240303.jar
└── Docs/               Documento de diseño, diagramas UML e historias de usuario
```

### Las capas

```mermaid
flowchart TB
    I["interfaz<br/>VentanaLogin · VentanaBase · Ventana{Socio,Empleado,Entrenador,Administrador}<br/>Panel* · Formulario · Mensajes · PanelGrafica*"]
    C["controlador<br/>Club (fachada)<br/>Gestor{Usuarios, Reservas, Ventas, Inventario, Equipos,<br/>Competencias, Entrenamientos, Turnos, Torneos, Estadisticas}"]
    L["logica (modelo)<br/>Usuario → Socio / Empleado → Entrenador / Administrador<br/>Producto · Venta · Torneo · Estadistica · Equipo · Partido…"]
    P["persistencia<br/>RepositorioDatos ← RepositorioJSON"]
    I --> C --> L
    C --> P
    P --> D[(datos/*.json)]
```

- **`Club`** crea todos los gestores en orden de dependencia y es lo único que la interfaz necesita conocer.
- **Un gestor por área** concentra las reglas: `GestorReservas`, `GestorVentas`, `GestorTorneos`, etc. Cada uno carga su archivo al crearse y **guarda después de cada operación que cambia datos**.
- **Permisos:** el gestor revisa el tipo de usuario (`Administrador`, `Entrenador`, `Socio`…). La interfaz solo oculta lo que no corresponde.
- **Errores:** los gestores lanzan `Exception` con un mensaje claro; la interfaz lo muestra con `Mensajes.error`.
- **Persistencia intercambiable:** `Club(RepositorioDatos)` recibe una interfaz. Hoy se usa `RepositorioJSON("datos")`; cambiar de almacenamiento es escribir otra clase que implemente la interfaz.
- **Gráficas:** `PanelGrafica` (abstracta, Java2D) con `PanelGraficaPastel`, `PanelGraficaBarras` y `PanelGraficaLineas`. Los datos salen de `GestorEstadisticas`, que devuelve `Map`s; el panel solo filtra y pinta.

### Componentes de interfaz reutilizables

| Clase | Qué hace |
|---|---|
| `VentanaBase` | Menú lateral + `CardLayout`. Cada rol solo llama `agregarSeccion(nombre, panel)` |
| `TablaPanel` | Tabla de solo lectura con encabezados |
| `Formulario` | Diálogo modal para pedir datos (texto, número, lista, clave) |
| `Mensajes` | Ventanas de información, error y confirmación |
| `DialogoCompra` | Pantalla de compra: productos, pedido, propina, puntos y bono |

---

## 7. Reglas de negocio más importantes

Se aplican en los gestores, no en la interfaz:

- **Ventas:** IVA 19 %; en cafetería, consumo 8 % más propina (0–100 %); empleados 15 % de descuento; código de descuento compartido 8 %; el bono de torneo **no** se combina con puntos; **no se mezclan** artículos de la tienda con productos de cafetería; no se vende bebida caliente a quien tiene una reserva cercana en Padel o Tenis de mesa; los snacks declaran sus alérgenos.
- **Reservas:** no se reserva en fechas pasadas ni en un horario ocupado; Padel solo admite *Dobles*; hay un máximo de instalaciones simultáneas por disciplina.
- **Torneos:** el socio debe estar inscrito en la disciplina **con el nivel del torneo**; 20 % de los cupos son preferenciales para los mejores del ranking; se necesitan **mínimo 2 participantes** para iniciar; el ranking sube o baja según el resultado (parte de 1000); los premiados reciben bonos de descuento.
- **Equipos y competencias:** un equipo solo se inscribe si cumple el mínimo de jugadores del deporte; la nómina de una competencia tiene mínimo 7 jugadores; solo el entrenador del equipo lo gestiona.
- **Turnos:** una solicitud de cambio se rechaza sola si deja una franja con menos de 2 entrenadores.
- **Inventario:** un empleado propone productos; el administrador los aprueba o rechaza.

---

## 8. Pruebas

Las pruebas JUnit 5 están en `test/pruebas` y prueban los **gestores y el modelo** (la interfaz no tiene reglas propias). Cada nombre indica la historia y el criterio, por ejemplo `hu_soc03_ca2_testInscribirJugadorCompetitivo` = historia SOC-03, criterio de aceptación 2. Usan carpetas temporales, así que **no modifican `datos/`**.

Para correrlas: clic derecho sobre `test/pruebas` → *Run As → JUnit Test*.

`DemoGraficas` (en `test/pruebas`) abre las gráficas con datos de ejemplo sin pasar por el login.

---

## 9. Nota sobre la consola

El paquete `consola` es la interfaz de texto de las entregas 1 y 2. La entrega 3 **no la usa para operar**: la aplicación se maneja por completo desde `VentanaLogin`. El paquete se conserva porque `VentanaLogin` reutiliza una constante (`Login.INTENTOS`, los 3 intentos de ingreso).

---

## 10. Problemas frecuentes

| Síntoma | Causa y solución |
|---|---|
| *«No se pudieron cargar los datos»* | La carpeta de trabajo no es la raíz del proyecto; ejecutar desde Eclipse en el proyecto `Entrega única` |
| Los datos quedaron «sucios» después de probar | `git checkout -- datos/` los restaura a la versión del repositorio |
| Error de `org.json` al compilar | Falta `lib/json-20240303.jar` en el *Build Path* (viene en el `.classpath`) |
| Los montos se ven con otro separador decimal | Depende de la configuración regional del equipo; no afecta los cálculos |
| Una práctica de Padel no se puede registrar dos veces | El resultado de un partido de práctica se registra una sola vez |
