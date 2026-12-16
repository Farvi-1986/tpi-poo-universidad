package com.untdf.universidad.model;

import com.untdf.universidad.model.cursada.Cursada;
import java.util.ArrayList;
import java.util.List;

public class Alumno {
    private final String legajo;
    private final String nombre;
    private final List<Carrera> carrerasInscriptas;
    private final List<Cursada> cursadas;

    public Alumno(String legajo, String nombre) {
        this.legajo = legajo;
        this.nombre = nombre;
        this.carrerasInscriptas = new ArrayList<>();
        this.cursadas = new ArrayList<>();
    }

    public String getLegajo() {
        return legajo;
    }

    public String getNombre() {
        return nombre;
    }

    public List<Carrera> getCarrerasInscriptas() {
        return carrerasInscriptas;
    }

    public List<Cursada> getCursadas() {
        return cursadas;
    }

    public void inscribirCarrera(Carrera carrera) {
        if (!carrerasInscriptas.contains(carrera)) {
            carrerasInscriptas.add(carrera);
        }
    }

    /** Da de baja al alumno de la carrera y elimina sus cursadas de materias de ese plan. */
    public void desinscribirCarrera(Carrera carrera) {
        carrerasInscriptas.remove(carrera);
        List<Materia> materiasPlan = carrera.getPlanDeEstudios().getMaterias();
        cursadas.removeIf(c -> materiasPlan.contains(c.getMateria()));
    }

    /** Elimina todas las cursadas del alumno de la materia indicada. Devuelve cuántas borró. */
    public int eliminarCursadasDe(Materia materia) {
        int antes = cursadas.size();
        cursadas.removeIf(c -> c.getMateria().equals(materia));
        return antes - cursadas.size();
    }

    public void registrarCursada(Cursada cursada) {
        cursadas.add(cursada);
    }

    public Cursada buscarCursada(Materia materia) {
        // Encontrar la cursada más reciente para la materia dada
        Cursada masReciente = null;
        for (Cursada c : cursadas) {
            if (c.getMateria().equals(materia)) {
                if (masReciente == null || c.getAnio() > masReciente.getAnio() || 
                    (c.getAnio() == masReciente.getAnio() && c.getCuatrimestre() > masReciente.getCuatrimestre())) {
                    masReciente = c;
                }
            }
        }
        return masReciente;
    }

    public boolean haAprobadoCursada(Materia materia) {
        Cursada c = buscarCursada(materia);
        return c != null && c.isCursadaAprobada();
    }

    public boolean haAprobadoFinal(Materia materia) {
        Cursada c = buscarCursada(materia);
        return c != null && c.isFinalAprobado();
    }

    /** Materias obligatorias del plan de la carrera cuyo final el alumno todavía no aprobó. */
    public List<Materia> obligatoriasPendientes(Carrera carrera) {
        List<Materia> pendientes = new ArrayList<>();
        for (Materia obligatoria : carrera.getPlanDeEstudios().getMateriasObligatorias()) {
            if (!haAprobadoFinal(obligatoria)) {
                pendientes.add(obligatoria);
            }
        }
        return pendientes;
    }

    /** Cantidad de materias optativas distintas del plan con el final aprobado. */
    public int optativasAprobadas(Carrera carrera) {
        int aprobadas = 0;
        for (Materia optativa : carrera.getPlanDeEstudios().getMateriasOptativas()) {
            if (haAprobadoFinal(optativa)) {
                aprobadas++;
            }
        }
        return aprobadas;
    }

    /**
     * Se gradúa si aprobó todas las obligatorias y al menos la cantidad mínima de optativas
     * que exige el plan de estudios de la carrera.
     */
    public boolean finalizoCarrera(Carrera carrera) {
        if (!carrerasInscriptas.contains(carrera)) {
            return false;
        }
        return obligatoriasPendientes(carrera).isEmpty()
                && optativasAprobadas(carrera) >= carrera.getPlanDeEstudios().getCantMinimaOptativas();
    }

    @Override
    public String toString() {
        return nombre + " (Legajo: " + legajo + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Alumno alumno = (Alumno) o;
        return legajo.equals(alumno.legajo);
    }

    @Override
    public int hashCode() {
        return legajo.hashCode();
    }
}
