package com.untdf.universidad.controller;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Carrera;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcion;
import com.untdf.universidad.model.condicion.impl.*;
import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;
import com.untdf.universidad.model.cursada.states.*;

import java.io.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UniversidadController {
    private final List<Alumno> alumnos;
    private final List<Carrera> carreras;
    private static final String DATA_DIR = "data";
    private boolean persistir = true;

    public UniversidadController() {
        this.alumnos = new ArrayList<>();
        this.carreras = new ArrayList<>();
    }

    public void setPersistir(boolean persistir) {
        this.persistir = persistir;
    }

    public List<Alumno> getAlumnos() {
        return alumnos;
    }

    public List<Carrera> getCarreras() {
        return carreras;
    }

    public Alumno registrarAlumno(String legajo, String nombre) {
        if (buscarAlumnoPorLegajo(legajo) != null) {
            throw new IllegalArgumentException("Ya existe un alumno con el legajo: " + legajo);
        }
        Alumno nuevo = new Alumno(legajo, nombre);
        alumnos.add(nuevo);
        guardarDatos();
        return nuevo;
    }

    public void registrarCarrera(Carrera carrera) {
        if (buscarCarreraPorCodigo(carrera.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una carrera con el código: " + carrera.getCodigo());
        }
        PlanDeEstudios plan = carrera.getPlanDeEstudios();
        plan.validarMinimoOptativas(plan.getCantMinimaOptativas());
        carreras.add(carrera);
        guardarDatos();
    }

    /** Cantidad de alumnos inscriptos en la carrera indicada. */
    public int contarAlumnosInscriptos(Carrera carrera) {
        int cantidad = 0;
        for (Alumno a : alumnos) {
            if (a.getCarrerasInscriptas().contains(carrera)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /** Modifica los datos editables de una carrera: nombre, mínimo de optativas y condición de inscripción. */
    public void editarCarrera(String codigo, String nombre, int cantMinimaOptativas, CondicionInscripcion condicion) {
        Carrera carrera = buscarCarreraPorCodigo(codigo);
        if (carrera == null) {
            throw new IllegalArgumentException("No existe una carrera con el código: " + codigo);
        }
        carrera.setNombre(nombre);
        carrera.getPlanDeEstudios().setCantMinimaOptativas(cantMinimaOptativas);
        carrera.getPlanDeEstudios().setCondicionInscripcion(condicion);
        guardarDatos();
    }

    /** Cantidad de cursadas (de todos los alumnos) de materias del plan de la carrera. */
    public int contarCursadas(Carrera carrera) {
        int cantidad = 0;
        for (Materia m : carrera.getPlanDeEstudios().getMaterias()) {
            cantidad += contarCursadas(m);
        }
        return cantidad;
    }

    /** Cantidad de cursadas (de todos los alumnos) de la materia. */
    public int contarCursadas(Materia materia) {
        int cantidad = 0;
        for (Alumno a : alumnos) {
            for (Cursada c : a.getCursadas()) {
                if (c.getMateria().equals(materia)) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    /**
     * Elimina una carrera. Si tiene alumnos inscriptos, los da de baja de la carrera
     * y borra sus cursadas de ese plan (la vista pide doble confirmación antes).
     */
    public void eliminarCarrera(String codigo) {
        Carrera carrera = buscarCarreraPorCodigo(codigo);
        if (carrera == null) {
            throw new IllegalArgumentException("No existe una carrera con el código: " + codigo);
        }
        for (Alumno a : alumnos) {
            if (a.getCarrerasInscriptas().contains(carrera)) {
                a.desinscribirCarrera(carrera);
            }
        }
        carreras.remove(carrera);
        guardarDatos();
    }

    /** Busca una materia por código en todas las carreras. */
    public Materia buscarMateriaEnCarreras(String codigoMateria) {
        for (Carrera c : carreras) {
            Materia m = c.getPlanDeEstudios().buscarMateriaPorCodigo(codigoMateria);
            if (m != null) {
                return m;
            }
        }
        return null;
    }

    private Carrera obtenerCarrera(String codigoCarrera) {
        Carrera carrera = buscarCarreraPorCodigo(codigoCarrera);
        if (carrera == null) {
            throw new IllegalArgumentException("No existe una carrera con el código: " + codigoCarrera);
        }
        return carrera;
    }

    private Materia obtenerMateria(PlanDeEstudios plan, String codigoMateria) {
        Materia materia = plan.buscarMateriaPorCodigo(codigoMateria);
        if (materia == null) {
            throw new IllegalArgumentException("No existe la materia " + codigoMateria + " en el plan.");
        }
        return materia;
    }

    private List<Materia> resolverCorrelativas(PlanDeEstudios plan, List<String> codigos) {
        List<Materia> resultado = new ArrayList<>();
        for (String cod : codigos) {
            resultado.add(obtenerMateria(plan, cod));
        }
        return resultado;
    }

    /** Agrega una materia nueva al plan de la carrera. El código debe ser único en todas las carreras. */
    public void agregarMateria(String codigoCarrera, String codigo, String nombre, int anio, int cuatrimestre,
                               boolean esOptativa, boolean promocionable, List<String> codigosCorrelativas) {
        Carrera carrera = obtenerCarrera(codigoCarrera);
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El código y el nombre de la materia son obligatorios.");
        }
        if (buscarMateriaEnCarreras(codigo) != null) {
            throw new IllegalArgumentException("Ya existe una materia con el código " + codigo + ".");
        }
        PlanDeEstudios plan = carrera.getPlanDeEstudios();
        Materia nueva = new Materia(codigo, nombre, anio, cuatrimestre, esOptativa);
        nueva.setPromocionable(promocionable);
        plan.agregarMateria(nueva, resolverCorrelativas(plan, codigosCorrelativas));
        guardarDatos();
    }

    /** Modifica una materia del plan; las cursadas existentes la siguen referenciando. */
    public void editarMateria(String codigoCarrera, String codigoActual, String codigoNuevo, String nombre,
                              int anio, int cuatrimestre, boolean esOptativa, boolean promocionable,
                              List<String> codigosCorrelativas) {
        PlanDeEstudios plan = obtenerCarrera(codigoCarrera).getPlanDeEstudios();
        Materia materia = obtenerMateria(plan, codigoActual);
        Materia otra = buscarMateriaEnCarreras(codigoNuevo);
        if (otra != null && otra != materia) {
            throw new IllegalArgumentException("Ya existe una materia con el código " + codigoNuevo + ".");
        }
        plan.modificarMateria(materia, codigoNuevo, nombre, anio, cuatrimestre, esOptativa, promocionable,
                resolverCorrelativas(plan, codigosCorrelativas));
        guardarDatos();
    }

    /**
     * Elimina una materia del plan, la quita de las correlativas de las demás y
     * borra las cursadas de los alumnos en esa materia (la vista pide doble confirmación antes).
     */
    public void eliminarMateria(String codigoCarrera, String codigoMateria) {
        PlanDeEstudios plan = obtenerCarrera(codigoCarrera).getPlanDeEstudios();
        Materia materia = obtenerMateria(plan, codigoMateria);
        plan.quitarMateria(materia);
        for (Alumno a : alumnos) {
            a.eliminarCursadasDe(materia);
        }
        guardarDatos();
    }

    public boolean inscribirAlumnoEnCarrera(String legajo, String codigoCarrera) {
        Alumno alumno = buscarAlumnoPorLegajo(legajo);
        Carrera carrera = buscarCarreraPorCodigo(codigoCarrera);
        
        if (alumno == null || carrera == null) {
            return false;
        }

        if (alumno.getCarrerasInscriptas().contains(carrera)) {
            throw new IllegalArgumentException(alumno.getNombre() + " ya está inscripto en " + carrera.getNombre() + ".");
        }
        alumno.inscribirCarrera(carrera);
        guardarDatos();
        return true;
    }

    public boolean puedeCursarMateria(Alumno alumno, Materia materia, Carrera carrera) {
        if (!alumno.getCarrerasInscriptas().contains(carrera)) {
            return false;
        }
        
        PlanDeEstudios plan = carrera.getPlanDeEstudios();
        if (!plan.getMaterias().contains(materia)) {
            return false;
        }

        // Si ya aprobó la materia (final o promoción), no la puede cursar de nuevo (ya está aprobada)
        if (alumno.haAprobadoFinal(materia)) {
            return false;
        }

        // Si la está cursando o ya la regularizó, no puede volver a inscribirse (solo recursar si desaprobó)
        Cursada ultima = alumno.buscarCursada(materia);
        if (ultima != null && !ultima.permiteReinscripcion()) {
            return false;
        }

        // Evaluar la estrategia de condición de inscripción definida por el plan de la carrera
        return plan.cumpleCondicionInscripcion(alumno, materia);
    }

    /** Requisitos de la condición de inscripción del plan que el alumno todavía no cumple para la materia. */
    public List<String> getRequisitosPendientes(Alumno alumno, Materia materia, Carrera carrera) {
        return carrera.getPlanDeEstudios().getCondicionInscripcion().requisitosPendientes(alumno, materia, carrera.getPlanDeEstudios());
    }

    public Cursada inscribirAlumnoEnMateria(Alumno alumno, Materia materia, Carrera carrera, int anio, int cuatrimestre) {
        if (!puedeCursarMateria(alumno, materia, carrera)) {
            throw new IllegalStateException("El alumno no cumple con los requisitos de inscripción para " + materia.getNombre());
        }

        // Registrar nueva cursada
        Cursada cursada = new Cursada(alumno, materia, anio, cuatrimestre);
        alumno.registrarCursada(cursada);
        guardarDatos();
        return cursada;
    }

    // --- Ciclo de vida de la cursada (State): el controlador delega y persiste ---

    public void registrarNotaParcial(Cursada cursada, int nota) {
        cursada.evaluarParcial(nota);
        guardarDatos();
    }

    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        cursada.finalizarCursada(apruebaCursada, promociona);
        guardarDatos();
    }

    public void registrarNotaFinal(Cursada cursada, int nota) {
        cursada.rendirFinal(nota);
        guardarDatos();
    }

    /** Carrera del alumno a cuyo plan pertenece la materia (null si no se encuentra). */
    public Carrera buscarCarreraDeMateria(Alumno alumno, Materia materia) {
        for (Carrera c : alumno.getCarrerasInscriptas()) {
            if (c.getPlanDeEstudios().getMaterias().contains(materia)) {
                return c;
            }
        }
        return null;
    }

    public List<Materia> getMateriasHabilitadasParaCursar(Alumno alumno, Carrera carrera) {
        List<Materia> habilitadas = new ArrayList<>();
        if (!alumno.getCarrerasInscriptas().contains(carrera)) {
            return habilitadas;
        }

        PlanDeEstudios plan = carrera.getPlanDeEstudios();
        for (Materia m : plan.getMaterias()) {
            if (puedeCursarMateria(alumno, m, carrera)) {
                habilitadas.add(m);
            }
        }
        return habilitadas;
    }

    public boolean verificarGraduacion(Alumno alumno, Carrera carrera) {
        return alumno.finalizoCarrera(carrera);
    }

    public Alumno buscarAlumnoPorLegajo(String legajo) {
        for (Alumno a : alumnos) {
            if (a.getLegajo().equals(legajo)) {
                return a;
            }
        }
        return null;
    }

    public Carrera buscarCarreraPorCodigo(String codigo) {
        for (Carrera c : carreras) {
            if (c.getCodigo().equals(codigo)) {
                return c;
            }
        }
        return null;
    }

    // --- GUARDAR Y CARGAR LOS CSV ---

    public void guardarDatos() {
        if (!persistir) return;
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 1. Guardar Carreras
        try (PrintWriter writer = createUTF8Writer(new File(dir, "carreras.csv"))) {
            for (Carrera c : carreras) {
                PlanDeEstudios plan = c.getPlanDeEstudios();
                writer.println(c.getCodigo() + "," + escapeCSV(c.getNombre()) + "," + plan.getCantMinimaOptativas() + "," +
                               plan.getCondicionInscripcion().getClass().getName());
            }
        } catch (IOException e) {
            System.err.println("Error al guardar carreras: " + e.getMessage());
        }

        // 2. Guardar Materias
        try (PrintWriter writer = createUTF8Writer(new File(dir, "materias.csv"))) {
            for (Carrera c : carreras) {
                for (Materia m : c.getPlanDeEstudios().getMaterias()) {
                    List<String> correlativaCodigos = new ArrayList<>();
                    for (Materia corr : m.getCorrelativas()) {
                        correlativaCodigos.add(corr.getCodigo());
                    }
                    String correlativasStr = String.join(";", correlativaCodigos);
                    writer.println(c.getCodigo() + "," + m.getCodigo() + "," + escapeCSV(m.getNombre()) + "," + 
                                   m.getAnio() + "," + m.getCuatrimestre() + "," + m.esOptativa() + "," + correlativasStr
                                   + "," + m.esPromocionable());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al guardar materias: " + e.getMessage());
        }

        // 3. Guardar Alumnos
        try (PrintWriter writer = createUTF8Writer(new File(dir, "alumnos.csv"))) {
            for (Alumno a : alumnos) {
                List<String> carreraCodigos = new ArrayList<>();
                for (Carrera c : a.getCarrerasInscriptas()) {
                    carreraCodigos.add(c.getCodigo());
                }
                String carrerasStr = String.join(";", carreraCodigos);
                writer.println(a.getLegajo() + "," + escapeCSV(a.getNombre()) + "," + carrerasStr);
            }
        } catch (IOException e) {
            System.err.println("Error al guardar alumnos: " + e.getMessage());
        }

        // 4. Guardar Cursadas
        try (PrintWriter writer = createUTF8Writer(new File(dir, "cursadas.csv"))) {
            for (Alumno a : alumnos) {
                for (Cursada cur : a.getCursadas()) {
                    writer.println(a.getLegajo() + "," + cur.getMateria().getCodigo() + "," + 
                                   cur.getAnio() + "," + cur.getCuatrimestre() + "," + 
                                   cur.getEstado().getNombre() + "," + cur.getNotaParcial() + "," + 
                                   cur.getNotaFinal());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al guardar cursadas: " + e.getMessage());
        }
    }

    public boolean cargarDatos() {
        File dir = new File(DATA_DIR);
        File fCarreras = new File(dir, "carreras.csv");
        File fMaterias = new File(dir, "materias.csv");
        File fAlumnos = new File(dir, "alumnos.csv");
        File fCursadas = new File(dir, "cursadas.csv");

        if (!fCarreras.exists() || !fMaterias.exists() || !fAlumnos.exists()) {
            return false;
        }

        alumnos.clear();
        carreras.clear();

        // 1. Cargar Carreras (cada una con el Builder de su plan)
        // LinkedHashMap conserva el orden del archivo (orden de alta de las carreras)
        Map<String, PlanDeEstudios.Builder> builders = new LinkedHashMap<>();
        Map<String, String> nombresCarreras = new LinkedHashMap<>();
        try (BufferedReader reader = createUTF8Reader(fCarreras)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Formato: codigo,nombre,cantMinimaOptativas,claseCondicionInscripcion
                String[] parts = line.split(SEPARADOR_CSV);
                if (parts.length >= 4) {
                    String cod = parts[0];
                    String nombre = unescapeCSV(parts[1]);
                    int minOpt = Integer.parseInt(parts[2]);
                    CondicionInscripcion cond = instanciarCondicion(parts[3]);
                    PlanDeEstudios.Builder b = new PlanDeEstudios.Builder()
                            .cantMinimaOptativas(minOpt)
                            .condicionInscripcion(cond);
                    builders.put(cod, b);
                    nombresCarreras.put(cod, nombre);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar carreras: " + e.getMessage());
            return false;
        }

        // 2. Cargar Materias
        // Para resolver correlativas, primero leemos y registramos todas las materias en el builder,
        // guardando en una lista temporal las dependencias para configurarlas en un segundo paso.
        class MateriaInfoTemp {
            final String carreraCod;
            final String materiaCod;
            final String correlativasRaw;
            MateriaInfoTemp(String cc, String mc, String cr) {
                this.carreraCod = cc;
                this.materiaCod = mc;
                this.correlativasRaw = cr;
            }
        }
        List<MateriaInfoTemp> tempMaterias = new ArrayList<>();

        try (BufferedReader reader = createUTF8Reader(fMaterias)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Formato: carrera,codigo,nombre,anio,cuatrimestre,esOptativa,correlativas(;),promocionable
                // (los archivos anteriores no tienen la última columna: se toma como no promocionable)
                String[] parts = line.split(SEPARADOR_CSV, 8);
                if (parts.length >= 6) {
                    String carreraCod = parts[0];
                    String materiaCod = parts[1];
                    String nombreMat = unescapeCSV(parts[2]);
                    int anio = Integer.parseInt(parts[3]);
                    int cuat = Integer.parseInt(parts[4]);
                    boolean esOpt = Boolean.parseBoolean(parts[5]);
                    String correlativasRaw = parts.length >= 7 ? parts[6] : "";
                    boolean promocionable = parts.length == 8 && Boolean.parseBoolean(parts[7].trim());

                    PlanDeEstudios.Builder builder = builders.get(carreraCod);
                    if (builder != null) {
                        if (esOpt) {
                            builder.agregarMateriaOptativa(materiaCod, nombreMat, anio, cuat);
                        } else {
                            builder.agregarMateriaObligatoria(materiaCod, nombreMat, anio, cuat);
                        }
                        if (promocionable) {
                            builder.marcarPromocionable(materiaCod);
                        }
                        tempMaterias.add(new MateriaInfoTemp(carreraCod, materiaCod, correlativasRaw));
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar materias: " + e.getMessage());
            return false;
        }

        // Configurar correlativas en los builders
        for (MateriaInfoTemp item : tempMaterias) {
            if (!item.correlativasRaw.isEmpty()) {
                String[] corrCodes = item.correlativasRaw.split(";");
                PlanDeEstudios.Builder builder = builders.get(item.carreraCod);
                for (String cCod : corrCodes) {
                    if (!cCod.trim().isEmpty()) {
                        builder.agregarCorrelativa(item.materiaCod, cCod);
                    }
                }
            }
        }

        // Construir Carreras finales y registrarlas en la lista del controlador
        for (String cCod : builders.keySet()) {
            PlanDeEstudios plan = builders.get(cCod).build();
            Carrera carrera = new Carrera(cCod, nombresCarreras.get(cCod), plan);
            carreras.add(carrera);
        }

        // 3. Cargar Alumnos
        try (BufferedReader reader = createUTF8Reader(fAlumnos)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", 3);
                if (parts.length >= 2) {
                    String legajo = parts[0];
                    String nombre = unescapeCSV(parts[1]);
                    String carrerasRaw = parts.length == 3 ? parts[2] : "";

                    Alumno alumno = new Alumno(legajo, nombre);
                    if (!carrerasRaw.isEmpty()) {
                        String[] cCodes = carrerasRaw.split(";");
                        for (String cc : cCodes) {
                            Carrera carreraObj = buscarCarreraPorCodigo(cc);
                            if (carreraObj != null) {
                                alumno.inscribirCarrera(carreraObj);
                            }
                        }
                    }
                    alumnos.add(alumno);
                }
            }
        } catch (IOException e) {
            System.err.println("Error al cargar alumnos: " + e.getMessage());
            return false;
        }

        // 4. Cargar Cursadas
        if (fCursadas.exists()) {
            try (BufferedReader reader = createUTF8Reader(fCursadas)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split(",");
                    if (parts.length >= 7) {
                        String legajo = parts[0];
                        String matCod = parts[1];
                        int anio = Integer.parseInt(parts[2]);
                        int cuat = Integer.parseInt(parts[3]);
                        String estadoStr = parts[4];
                        int notaParcial = Integer.parseInt(parts[5]);
                        int notaFinal = Integer.parseInt(parts[6]);

                        Alumno al = buscarAlumnoPorLegajo(legajo);
                        if (al != null) {
                            // Buscar materia en los planes de estudios del alumno
                            Materia materiaObj = null;
                            for (Carrera ca : al.getCarrerasInscriptas()) {
                                materiaObj = ca.getPlanDeEstudios().buscarMateriaPorCodigo(matCod);
                                if (materiaObj != null) break;
                            }

                            if (materiaObj != null) {
                                Cursada cursada = new Cursada(al, materiaObj, anio, cuat);
                                cursada.setNotaParcial(notaParcial);
                                cursada.setNotaFinal(notaFinal);
                                cursada.setEstado(instanciarEstado(estadoStr));
                                al.registrarCursada(cursada);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Error al cargar cursadas: " + e.getMessage());
                return false;
            }
        }

        return true;
    }

    // Separa por comas que no estén escapadas con "\" (ver escapeCSV)
    private static final String SEPARADOR_CSV = "(?<!\\\\),";

    private String escapeCSV(String value) {
        return value.replace(",", "\\,");
    }

    private String unescapeCSV(String value) {
        return value.replace("\\,", ",");
    }

    private CondicionInscripcion instanciarCondicion(String className) {
        if (className.contains("CondicionInscripcionB")) return new CondicionInscripcionB();
        if (className.contains("CondicionInscripcionC")) return new CondicionInscripcionC();
        if (className.contains("CondicionInscripcionD")) return new CondicionInscripcionD();
        if (className.contains("CondicionInscripcionE")) return new CondicionInscripcionE();
        return new CondicionInscripcionA();
    }

    private CursadaState instanciarEstado(String nombreEstado) {
        switch (nombreEstado) {
            case "ParcialAprobado": return new ParcialAprobadoState();
            case "ParcialDesaprobado": return new ParcialDesaprobadoState();
            case "CursadaAprobada": return new CursadaAprobadaState();
            case "Promocionada": return new PromocionadaState();
            case "CursadaDesaprobada": return new CursadaDesaprobadaState();
            default: return new InscriptoState();
        }
    }

    private java.io.PrintWriter createUTF8Writer(File file) throws IOException {
        return new java.io.PrintWriter(new java.io.OutputStreamWriter(new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8));
    }

    private java.io.BufferedReader createUTF8Reader(File file) throws IOException {
        return new java.io.BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(file), java.nio.charset.StandardCharsets.UTF_8));
    }
}
