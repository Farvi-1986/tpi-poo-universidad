# Sistema de Gestión Universitaria (TPI POO)

Aplicación de escritorio en **Java Swing** para gestionar alumnos, carreras, planes de estudio y cursadas de una universidad.
Trabajo Práctico Integrador de **Programación Orientada a Objetos** (UNTDF, 2025).

## Qué hace

- **Alta y registro** de alumnos y de carreras. El plan de estudios se arma materia por materia, con sus correlativas y su régimen de promoción.
- **Inscripción a carreras y a materias**, con una pantalla al estilo SIU-Guaraní. Si una materia no está habilitada, muestra qué le falta al alumno.
- **Gestión de cursadas:** nota del parcial, cierre de la cursada (regular, promocionada o desaprobada) y final.
- **Estado y avance:** historial académico, materias habilitadas para cursar, barra de avance y verificación de graduación.
- **Planes de estudio:** ver, editar y eliminar carreras y materias.
- **Persistencia en CSV:** los datos se guardan en `data/` y se vuelven a cargar al abrir la app.
- Modo oscuro y tamaño de letra ajustable.

## Diseño

La app está organizada en **MVC**: la vista (`MainFrame`) le pide todo al controlador (`UniversidadController`), y el controlador trabaja con el modelo.

Usa tres patrones de diseño:

| Patrón | Dónde | Para qué |
|---|---|---|
| **Builder** | `PlanDeEstudios.Builder` | Armar el plan paso a paso (materias, correlativas, optativas, condición) y validarlo al final con `build()` |
| **Strategy** | `CondicionInscripcion` + condiciones `A` a `E` | Cada carrera elige su regla para inscribirse a una materia, y se puede cambiar sin tocar el resto del código |
| **State** | `Cursada` + `CursadaState` (6 estados) | La cursada cambia de estado sola según las notas y cada estado decide qué acciones se permiten |

### Condiciones de inscripción

| | Regla |
|---|---|
| **A** | Cursada aprobada de las correlativas |
| **B** | Final aprobado de las correlativas |
| **C** | Cursada de las correlativas + finales de todas las materias de 5 o más cuatrimestres antes |
| **D** | Cursada de las correlativas + finales de todas las materias de 3 o más cuatrimestres antes |
| **E** | Final de las correlativas + finales de todas las materias de 3 o más cuatrimestres antes |

### Estados de una cursada

`Inscripto` → `ParcialAprobado` / `ParcialDesaprobado` → `CursadaAprobada` (regular) / `Promocionada` / `CursadaDesaprobada`

### Diagrama de clases

![Diagrama de clases](docs/diagrama-clases.png)

## Cómo ejecutarlo

Requiere **Java 17** o superior. Desde la raíz del proyecto:

```bash
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin com.untdf.universidad.Main
```

En Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin com.untdf.universidad.Main
```

Hay que ejecutarlo desde la raíz para que encuentre la carpeta `data/`. Si no encuentra los CSV, genera datos de ejemplo.

## Datos de ejemplo

Vienen 5 carreras (una por cada condición de inscripción) y 11 alumnos con historiales pensados para mostrar cada regla:

- **Fabri (A) a Fabri (E):** un perfil por condición, con materias habilitadas y bloqueadas.
- **Fabri (Graduado):** terminó la carrera.
- **Lucía Gómez:** puede anotarse a 5º año de Ingeniería (cumple la condición C).
- **Martín Pérez:** debe un final de 1º año, así que no puede pasar a 4º.
- **Sofía Ramírez:** desaprobó un parcial y puede recursar.
- **Tomás Díaz:** desaprobó un final, sigue regular.
- **Valentina López:** materias cursando y con el parcial aprobado.

## Estructura

```
src/main/java/com/untdf/universidad/
├── Main.java                              arranque y datos de ejemplo
├── view/MainFrame.java                    vista: las 5 pestañas
├── controller/UniversidadController.java  controlador y CSV
└── model/
    ├── Alumno, Carrera, Materia, PlanDeEstudios (con su Builder)
    ├── condicion/                         Strategy: interfaz, clase base y condiciones A-E
    └── cursada/                           State: Cursada, CursadaState y los 6 estados
data/                                      base de datos en CSV
docs/                                      diagrama de clases (PNG y PDF)
```

## Autor

Fabrizio Verdu ([@Farvi-1986](https://github.com/Farvi-1986)), estudiante de Sistemas en la UNTDF.
