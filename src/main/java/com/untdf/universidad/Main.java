package com.untdf.universidad;

import com.untdf.universidad.controller.UniversidadController;
import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Carrera;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.impl.*;
import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.view.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Inicializar Controlador
        UniversidadController controller = new UniversidadController();

        // 2. Intentar cargar datos de la base de datos CSV.
        // Si no existen archivos, se crea el conjunto de datos por defecto.
        boolean datosCargados = controller.cargarDatos();

        if (!datosCargados) {
            System.out.println("No se encontró base de datos previa. Generando base de datos inicial por defecto...");
            generarBaseDeDatosPorDefecto(controller);
        } else {
            System.out.println("Base de datos cargada exitosamente desde archivos CSV.");
        }

        // 3. Iniciar la Interfaz Gráfica Swing
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }

    /**
     * Configuración estática de la demo: 5 carreras (una por cada condición de inscripción A-E)
     * y 11 alumnos con historiales pensados para mostrar distintos casos.
     * Las inscripciones a materias pasan por el controlador, así que cada una respeta
     * la condición de inscripción del plan de su carrera.
     */
    private static void generarBaseDeDatosPorDefecto(UniversidadController controller) {
        // No escribir los CSV en cada alta: se guarda todo una sola vez al final
        controller.setPersistir(false);

        // =====================================================================
        // CARRERAS Y PLANES DE ESTUDIO (patrón Builder + Strategy)
        // =====================================================================

        // 1. Licenciatura en Sistemas - Condición D
        //    (cursadas de correlativas + finales de las materias de 3 cuatrimestres previos)
        PlanDeEstudios planLS = new PlanDeEstudios.Builder()
                .cantMinimaOptativas(1)
                .condicionInscripcion(new CondicionInscripcionD())
                // Año 1, Cuatrimestre 1
                .agregarMateriaObligatoria("IP", "Introducción a la Programación", 1, 1)
                .agregarMateriaObligatoria("AL1", "Álgebra I", 1, 1)
                .agregarMateriaObligatoria("SYS1", "Sistemas y Organizaciones", 1, 1)
                // Año 1, Cuatrimestre 2
                .agregarMateriaObligatoria("POO", "Programación Orientada a Objetos", 1, 2)
                .agregarMateriaObligatoria("BD1", "Bases de Datos I", 1, 2)
                .agregarMateriaObligatoria("AN1", "Análisis Matemático I", 1, 2)
                // Año 2, Cuatrimestre 1
                .agregarMateriaObligatoria("POO2", "Programación Orientada a Objetos II", 2, 1)
                .agregarMateriaObligatoria("BD2", "Bases de Datos II", 2, 1)
                // Año 2, Cuatrimestre 2
                .agregarMateriaObligatoria("DS", "Diseño de Sistemas", 2, 2)
                .agregarMateriaOptativa("IA", "Introducción a la Inteligencia Artificial (Opt)", 2, 2)
                .agregarMateriaOptativa("UX", "Diseño de Interfaces y UX (Opt)", 2, 2)
                // Año 3, Cuatrimestre 2
                .agregarMateriaObligatoria("PP", "Proyecto Profesional", 3, 2)
                // Correlatividades
                .agregarCorrelativa("POO", "IP")
                .agregarCorrelativa("BD1", "IP")
                .agregarCorrelativa("AN1", "AL1")
                .agregarCorrelativa("POO2", "POO")
                .agregarCorrelativa("BD2", "BD1")
                .agregarCorrelativa("DS", "BD2")
                .agregarCorrelativa("PP", "DS")
                // Régimen de promoción
                .marcarPromocionable("IP", "AL1", "SYS1", "POO", "BD1", "AN1", "BD2", "IA")
                .build();
        Carrera ls = new Carrera("LS", "Licenciatura en Sistemas", planLS);
        controller.registrarCarrera(ls);

        // 2. Tecnicatura Universitaria en Programación - Condición B
        //    (finales aprobados de las correlativas)
        PlanDeEstudios planTUP = new PlanDeEstudios.Builder()
                .cantMinimaOptativas(0)
                .condicionInscripcion(new CondicionInscripcionB())
                .agregarMateriaObligatoria("IPT", "Introducción a la Programación (TUP)", 1, 1)
                .agregarMateriaObligatoria("MATT", "Matemática Aplicada (TUP)", 1, 1)
                .agregarMateriaObligatoria("POOT", "Programación Orientada a Objetos (TUP)", 1, 2)
                .agregarMateriaObligatoria("BDT", "Bases de Datos (TUP)", 1, 2)
                .agregarMateriaObligatoria("LABT", "Laboratorio de Programación Avanzada", 2, 1)
                .agregarMateriaObligatoria("WEBT", "Desarrollo Web", 2, 1)
                .agregarCorrelativa("POOT", "IPT")
                .agregarCorrelativa("BDT", "IPT")
                .agregarCorrelativa("LABT", "POOT")
                .agregarCorrelativa("WEBT", "BDT")
                // Régimen de promoción
                .marcarPromocionable("IPT", "BDT", "WEBT")
                .build();
        Carrera tup = new Carrera("TUP", "Tecnicatura Universitaria en Programación", planTUP);
        controller.registrarCarrera(tup);

        // 3. Analista Universitario de Sistemas - Condición A
        //    (cursadas aprobadas de las correlativas)
        PlanDeEstudios planAUS = new PlanDeEstudios.Builder()
                .cantMinimaOptativas(1)
                .condicionInscripcion(new CondicionInscripcionA())
                .agregarMateriaObligatoria("P1", "Programación I", 1, 1)
                .agregarMateriaObligatoria("MD", "Matemática Discreta", 1, 1)
                .agregarMateriaObligatoria("P2", "Programación II", 1, 2)
                .agregarMateriaObligatoria("ARQ", "Arquitectura de Computadoras", 1, 2)
                .agregarMateriaObligatoria("BDA", "Bases de Datos", 2, 1)
                .agregarMateriaObligatoria("SO", "Sistemas Operativos", 2, 1)
                .agregarMateriaObligatoria("IS", "Ingeniería de Software", 2, 2)
                .agregarMateriaObligatoria("RED", "Redes", 2, 2)
                .agregarMateriaObligatoria("PF", "Proyecto Final", 3, 1)
                .agregarMateriaOptativa("MOV", "Desarrollo Móvil (Opt)", 3, 1)
                .agregarMateriaOptativa("SEG", "Seguridad Informática (Opt)", 3, 1)
                .agregarCorrelativa("P2", "P1")
                .agregarCorrelativa("BDA", "P2")
                .agregarCorrelativa("SO", "ARQ")
                .agregarCorrelativa("IS", "BDA")
                .agregarCorrelativa("RED", "SO")
                .agregarCorrelativa("PF", "IS")
                .agregarCorrelativa("MOV", "P2")
                .agregarCorrelativa("SEG", "RED")
                // Régimen de promoción
                .marcarPromocionable("MD", "P2")
                .build();
        Carrera aus = new Carrera("AUS", "Analista Universitario de Sistemas", planAUS);
        controller.registrarCarrera(aus);

        // 4. Ingeniería en Informática - Condición C
        //    (cursadas de correlativas + finales de las materias de 5 cuatrimestres previos)
        PlanDeEstudios planINF = new PlanDeEstudios.Builder()
                .cantMinimaOptativas(2)
                .condicionInscripcion(new CondicionInscripcionC())
                .agregarMateriaObligatoria("ALG", "Algoritmos y Estructuras de Datos", 1, 1)
                .agregarMateriaObligatoria("CAL1", "Cálculo I", 1, 1)
                .agregarMateriaObligatoria("PAR", "Paradigmas de Programación", 1, 2)
                .agregarMateriaObligatoria("CAL2", "Cálculo II", 1, 2)
                .agregarMateriaObligatoria("DDS", "Diseño de Software", 2, 1)
                .agregarMateriaObligatoria("PROB", "Probabilidad y Estadística", 2, 1)
                .agregarMateriaObligatoria("GDD", "Gestión de Datos", 2, 2)
                .agregarMateriaObligatoria("SOP", "Sistemas Operativos (INF)", 2, 2)
                .agregarMateriaObligatoria("ADS", "Arquitectura de Software", 3, 1)
                .agregarMateriaOptativa("IAI", "Inteligencia Artificial (Opt)", 3, 1)
                .agregarMateriaObligatoria("TAC", "Teoría de la Computación", 3, 2)
                .agregarMateriaObligatoria("RDS", "Redes de Datos", 3, 2)
                .agregarMateriaOptativa("NUB", "Computación en la Nube (Opt)", 4, 1)
                .agregarMateriaOptativa("VIS", "Visión por Computadora (Opt)", 4, 1)
                .agregarMateriaObligatoria("PIN", "Proyecto Integrador", 4, 2)
                // Año 5
                .agregarMateriaObligatoria("SDI", "Sistemas Distribuidos", 5, 1)
                .agregarMateriaObligatoria("SEGI", "Seguridad de la Información", 5, 1)
                .agregarMateriaObligatoria("TFI", "Trabajo Final", 5, 2)
                .agregarCorrelativa("PAR", "ALG")
                .agregarCorrelativa("CAL2", "CAL1")
                .agregarCorrelativa("DDS", "PAR")
                .agregarCorrelativa("PROB", "CAL2")
                .agregarCorrelativa("GDD", "DDS")
                .agregarCorrelativa("SOP", "PAR")
                .agregarCorrelativa("ADS", "GDD")
                .agregarCorrelativa("IAI", "PROB")
                .agregarCorrelativa("TAC", "PROB")
                .agregarCorrelativa("RDS", "SOP")
                .agregarCorrelativa("NUB", "SOP")
                .agregarCorrelativa("VIS", "IAI")
                .agregarCorrelativa("PIN", "ADS")
                .agregarCorrelativa("SDI", "RDS")
                .agregarCorrelativa("SEGI", "RDS")
                .agregarCorrelativa("TFI", "PIN")
                // Régimen de promoción
                .marcarPromocionable("ALG", "CAL1", "DDS", "GDD")
                .build();
        Carrera inf = new Carrera("INF", "Ingeniería en Informática", planINF);
        controller.registrarCarrera(inf);

        // 5. Tecnicatura Universitaria en Ciencia de Datos - Condición E
        //    (finales de correlativas + finales de las materias de 3 cuatrimestres previos)
        PlanDeEstudios planTCD = new PlanDeEstudios.Builder()
                .cantMinimaOptativas(1)
                .condicionInscripcion(new CondicionInscripcionE())
                .agregarMateriaObligatoria("PYD", "Programación para Datos", 1, 1)
                .agregarMateriaObligatoria("EST1", "Estadística I", 1, 1)
                .agregarMateriaObligatoria("BDD", "Bases de Datos para Analítica", 1, 2)
                .agregarMateriaObligatoria("EST2", "Estadística II", 1, 2)
                .agregarMateriaObligatoria("ML", "Aprendizaje Automático", 2, 1)
                .agregarMateriaObligatoria("VDD", "Visualización de Datos", 2, 2)
                .agregarMateriaOptativa("BIG", "Big Data (Opt)", 2, 2)
                .agregarMateriaOptativa("NLP", "Procesamiento de Lenguaje Natural (Opt)", 2, 2)
                .agregarMateriaObligatoria("PFD", "Práctica Profesional en Datos", 3, 1)
                .agregarCorrelativa("BDD", "PYD")
                .agregarCorrelativa("EST2", "EST1")
                .agregarCorrelativa("ML", "BDD")
                .agregarCorrelativa("VDD", "BDD")
                .agregarCorrelativa("BIG", "BDD")
                .agregarCorrelativa("NLP", "ML")
                .agregarCorrelativa("PFD", "ML")
                // Régimen de promoción
                .marcarPromocionable("EST1", "VDD", "BIG")
                .build();
        Carrera tcd = new Carrera("TCD", "Tecnicatura Universitaria en Ciencia de Datos", planTCD);
        controller.registrarCarrera(tcd);

        // =====================================================================
        // PERFILES DE DEMOSTRACIÓN: uno por condición de inscripción (A-E)
        // Cada perfil está en la carrera que usa esa condición y tiene un historial
        // armado para que en Inscripciones / Estado & Avance se vea la regla en acción.
        // =====================================================================
        Alumno perfilA = controller.registrarAlumno("1001", "Fabri (A)");
        Alumno perfilB = controller.registrarAlumno("1002", "Fabri (B)");
        Alumno perfilC = controller.registrarAlumno("1003", "Fabri (C)");
        Alumno perfilD = controller.registrarAlumno("1004", "Fabri (D)");
        Alumno perfilE = controller.registrarAlumno("1005", "Fabri (E)");
        Alumno graduado = controller.registrarAlumno("1006", "Fabri (Graduado)");

        controller.inscribirAlumnoEnCarrera("1001", "AUS");
        controller.inscribirAlumnoEnCarrera("1002", "TUP");
        controller.inscribirAlumnoEnCarrera("1003", "INF");
        controller.inscribirAlumnoEnCarrera("1004", "LS");
        controller.inscribirAlumnoEnCarrera("1005", "TCD");
        controller.inscribirAlumnoEnCarrera("1006", "TUP");

        // --- Fabri (A) - AUS, Condición A: alcanza con la CURSADA aprobada de la correlativa ---
        //   * Programación I regularizada SIN final  -> Programación II: Disponible
        //   * Arquitectura recién inscripta (cursando) -> Sistemas Operativos: No habilitada
        regulariza(cursar(controller, perfilA, aus, "P1", 2025, 1), 7);
        promociona(cursar(controller, perfilA, aus, "MD", 2025, 1), 8);
        cursar(controller, perfilA, aus, "ARQ", 2026, 2);

        // --- Fabri (B) - TUP, Condición B: hace falta el FINAL aprobado de la correlativa ---
        //   * POO con final aprobado        -> Laboratorio: Disponible
        //   * Bases de Datos regular sin final -> Desarrollo Web: No habilitada
        promociona(cursar(controller, perfilB, tup, "IPT", 2025, 1), 9);
        apruebaFinal(cursar(controller, perfilB, tup, "MATT", 2025, 1), 6, 7);
        apruebaFinal(cursar(controller, perfilB, tup, "POOT", 2025, 2), 7, 8);
        regulariza(cursar(controller, perfilB, tup, "BDT", 2025, 2), 6);

        // --- Fabri (C) - INF, Condición C: cursadas de correlativas + finales de 5 o más
        //     cuatrimestres atrás ---
        //   * Gestión de Datos regular sin final -> Arquitectura de Software (3er año 1er cuat.): Disponible
        //   * Nunca rindió el final de Algoritmos (1er año 1er cuat.) -> Teoría de la Computación
        //     y Redes de Datos (3er año 2do cuat.): No habilitadas, aunque tenga las correlativas
        regulariza(cursar(controller, perfilC, inf, "ALG", 2024, 1), 6);
        promociona(cursar(controller, perfilC, inf, "CAL1", 2024, 1), 9);
        apruebaFinal(cursar(controller, perfilC, inf, "PAR", 2024, 2), 7, 8);
        apruebaFinal(cursar(controller, perfilC, inf, "CAL2", 2024, 2), 6, 6);
        promociona(cursar(controller, perfilC, inf, "DDS", 2025, 1), 8);
        apruebaFinal(cursar(controller, perfilC, inf, "PROB", 2025, 1), 5, 7);
        regulariza(cursar(controller, perfilC, inf, "GDD", 2025, 2), 8);
        apruebaFinal(cursar(controller, perfilC, inf, "SOP", 2025, 2), 6, 8);

        // --- Fabri (D) - LS, Condición D: cursadas de correlativas + finales de 3 o más
        //     cuatrimestres atrás ---
        //   * POO regular sin final -> POO II (2do año 1er cuat.): Disponible
        //   * Debe el final de Álgebra I (1er año 1er cuat.) -> Diseño de Sistemas y las
        //     optativas de 2do año 2do cuat.: No habilitadas
        promociona(cursar(controller, perfilD, ls, "IP", 2025, 1), 8);
        regulariza(cursar(controller, perfilD, ls, "AL1", 2025, 1), 6);
        promociona(cursar(controller, perfilD, ls, "SYS1", 2025, 1), 9);
        regulariza(cursar(controller, perfilD, ls, "POO", 2025, 2), 7);
        promociona(cursar(controller, perfilD, ls, "BD1", 2025, 2), 8);
        apruebaFinal(cursar(controller, perfilD, ls, "AN1", 2025, 2), 6, 7);
        regulariza(cursar(controller, perfilD, ls, "BD2", 2026, 1), 7);

        // --- Fabri (E) - TCD, Condición E: FINALES de correlativas + finales de 3 o más
        //     cuatrimestres atrás ---
        //   * Final de Bases de Datos aprobado -> Visualización y Big Data: Disponibles
        //   * Aprendizaje Automático regular sin final -> Procesamiento de Lenguaje: No habilitada
        //   * Además debe el final de Estadística II -> Práctica Profesional: No habilitada
        apruebaFinal(cursar(controller, perfilE, tcd, "PYD", 2025, 1), 7, 8);
        promociona(cursar(controller, perfilE, tcd, "EST1", 2025, 1), 8);
        apruebaFinal(cursar(controller, perfilE, tcd, "BDD", 2025, 2), 8, 7);
        regulariza(cursar(controller, perfilE, tcd, "EST2", 2025, 2), 6);
        regulariza(cursar(controller, perfilE, tcd, "ML", 2026, 1), 7);

        // --- Fabri (Graduado) - TUP: aprobó todas las materias (la TUP no exige optativas) ---
        promociona(cursar(controller, graduado, tup, "IPT", 2024, 1), 9);
        apruebaFinal(cursar(controller, graduado, tup, "MATT", 2024, 1), 6, 7);
        apruebaFinal(cursar(controller, graduado, tup, "POOT", 2024, 2), 7, 8);
        promociona(cursar(controller, graduado, tup, "BDT", 2024, 2), 8);
        apruebaFinal(cursar(controller, graduado, tup, "LABT", 2025, 1), 6, 9);
        promociona(cursar(controller, graduado, tup, "WEBT", 2025, 1), 10);

        // =====================================================================
        // ALUMNOS CON OTROS CASOS
        // =====================================================================
        Alumno lucia = controller.registrarAlumno("1007", "Lucía Gómez");
        Alumno martin = controller.registrarAlumno("1008", "Martín Pérez");
        Alumno sofia = controller.registrarAlumno("1009", "Sofía Ramírez");
        Alumno tomas = controller.registrarAlumno("1010", "Tomás Díaz");
        Alumno valentina = controller.registrarAlumno("1011", "Valentina López");

        controller.inscribirAlumnoEnCarrera("1007", "INF");
        controller.inscribirAlumnoEnCarrera("1008", "INF");
        controller.inscribirAlumnoEnCarrera("1009", "AUS");
        controller.inscribirAlumnoEnCarrera("1010", "LS");
        controller.inscribirAlumnoEnCarrera("1011", "TCD");

        // --- Lucía Gómez - INF, Condición C: tiene todos los finales de 1ro y 2do año ---
        //   * Las materias de 5to año (Sistemas Distribuidos, Seguridad, Trabajo Final): Disponibles
        promociona(cursar(controller, lucia, inf, "ALG", 2022, 1), 9);
        apruebaFinal(cursar(controller, lucia, inf, "CAL1", 2022, 1), 7, 8);
        apruebaFinal(cursar(controller, lucia, inf, "PAR", 2022, 2), 8, 9);
        apruebaFinal(cursar(controller, lucia, inf, "CAL2", 2022, 2), 6, 7);
        promociona(cursar(controller, lucia, inf, "DDS", 2023, 1), 9);
        apruebaFinal(cursar(controller, lucia, inf, "PROB", 2023, 1), 7, 7);
        promociona(cursar(controller, lucia, inf, "GDD", 2023, 2), 8);
        apruebaFinal(cursar(controller, lucia, inf, "SOP", 2023, 2), 7, 8);
        apruebaFinal(cursar(controller, lucia, inf, "ADS", 2024, 1), 8, 8);
        apruebaFinal(cursar(controller, lucia, inf, "IAI", 2024, 1), 9, 9);
        regulariza(cursar(controller, lucia, inf, "TAC", 2024, 2), 6);
        apruebaFinal(cursar(controller, lucia, inf, "RDS", 2024, 2), 7, 6);
        apruebaFinal(cursar(controller, lucia, inf, "NUB", 2025, 1), 8, 9);
        regulariza(cursar(controller, lucia, inf, "VIS", 2025, 1), 7);
        regulariza(cursar(controller, lucia, inf, "PIN", 2025, 2), 8);

        // --- Martín Pérez - INF, Condición C: terminó 3er año pero debe el final de Cálculo II ---
        //   * Cálculo II es de 1er año 2do cuat.: todo 4to y 5to año queda No habilitado
        apruebaFinal(cursar(controller, martin, inf, "ALG", 2023, 1), 7, 7);
        promociona(cursar(controller, martin, inf, "CAL1", 2023, 1), 8);
        apruebaFinal(cursar(controller, martin, inf, "PAR", 2023, 2), 6, 7);
        regulariza(cursar(controller, martin, inf, "CAL2", 2023, 2), 5);
        promociona(cursar(controller, martin, inf, "DDS", 2024, 1), 8);
        apruebaFinal(cursar(controller, martin, inf, "PROB", 2024, 1), 6, 6);
        promociona(cursar(controller, martin, inf, "GDD", 2024, 2), 9);
        apruebaFinal(cursar(controller, martin, inf, "SOP", 2024, 2), 7, 7);
        apruebaFinal(cursar(controller, martin, inf, "ADS", 2025, 1), 7, 8);
        apruebaFinal(cursar(controller, martin, inf, "IAI", 2025, 1), 8, 7);
        apruebaFinal(cursar(controller, martin, inf, "TAC", 2025, 2), 6, 6);
        regulariza(cursar(controller, martin, inf, "RDS", 2025, 2), 7);

        // --- Sofía Ramírez - AUS, Condición A: desaprobó el parcial de Programación II ---
        //   * La cursada quedó desaprobada -> Programación II: Disponible para recursar
        regulariza(cursar(controller, sofia, aus, "P1", 2025, 1), 8);
        promociona(cursar(controller, sofia, aus, "MD", 2025, 1), 7);
        desaprueba(cursar(controller, sofia, aus, "P2", 2025, 2), 2);

        // --- Tomás Díaz - LS, Condición D: regularizó POO pero desaprobó el final (2) ---
        //   * Sigue regular en POO y puede volver a rendir el final
        promociona(cursar(controller, tomas, ls, "IP", 2025, 1), 9);
        apruebaFinal(cursar(controller, tomas, ls, "AL1", 2025, 1), 6, 6);
        promociona(cursar(controller, tomas, ls, "SYS1", 2025, 1), 8);
        apruebaFinal(cursar(controller, tomas, ls, "POO", 2025, 2), 7, 2);

        // --- Valentina López - TCD, Condición E: recién empieza ---
        //   * Programación para Datos: cursando (inscripta)
        //   * Estadística I: parcial aprobado, falta cerrar la cursada
        cursar(controller, valentina, tcd, "PYD", 2026, 1);
        cursar(controller, valentina, tcd, "EST1", 2026, 1).evaluarParcial(8);

        // Guardar en la base de datos inicial
        controller.setPersistir(true);
        controller.guardarDatos();
    }

    // ---------------------------------------------------------------------
    // Ayudas para cargar historiales de forma legible
    // ---------------------------------------------------------------------

    /** Inscribe al alumno en la materia validando la condición de inscripción del plan. */
    private static Cursada cursar(UniversidadController controller, Alumno alumno, Carrera carrera,
                                  String codigoMateria, int anio, int cuatrimestre) {
        Materia materia = carrera.getPlanDeEstudios().buscarMateriaPorCodigo(codigoMateria);
        return controller.inscribirAlumnoEnMateria(alumno, materia, carrera, anio, cuatrimestre);
    }

    /** Aprueba el parcial y promociona (cuenta como final aprobado). */
    private static void promociona(Cursada cursada, int notaParcial) {
        cursada.evaluarParcial(notaParcial);
        cursada.finalizarCursada(true, true);
    }

    /** Aprueba el parcial y la cursada, sin rendir el final todavía. */
    private static void regulariza(Cursada cursada, int notaParcial) {
        cursada.evaluarParcial(notaParcial);
        cursada.finalizarCursada(true, false);
    }

    /** Regulariza la cursada y rinde el final (nota menor a 4 = final desaprobado). */
    private static void apruebaFinal(Cursada cursada, int notaParcial, int notaFinal) {
        regulariza(cursada, notaParcial);
        cursada.rendirFinal(notaFinal);
    }

    /** Desaprueba el parcial: la cursada queda desaprobada y debe recursar. */
    private static void desaprueba(Cursada cursada, int notaParcial) {
        cursada.evaluarParcial(notaParcial);
        cursada.finalizarCursada(false, false);
    }
}
