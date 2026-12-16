package com.untdf.universidad.model.condicion;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;

import java.util.List;

/**
 * Chequeos comunes que combinan las condiciones A-E. Cada condición concreta
 * decide cuáles aplica en requisitosPendientes(...).
 */
public abstract class CondicionInscripcionBase implements CondicionInscripcion {

    /** Agrega las correlativas de la materia cuya cursada el alumno no aprobó. */
    protected void faltanCursadasDeCorrelativas(Alumno alumno, Materia materia, List<String> pendientes) {
        for (Materia correlativa : materia.getCorrelativas()) {
            if (!alumno.haAprobadoCursada(correlativa)) {
                pendientes.add(correlativa.getNombre() + " (falta la cursada aprobada)");
            }
        }
    }

    /** Agrega las correlativas de la materia cuyo final el alumno no aprobó. */
    protected void faltanFinalesDeCorrelativas(Alumno alumno, Materia materia, List<String> pendientes) {
        for (Materia correlativa : materia.getCorrelativas()) {
            if (!alumno.haAprobadoFinal(correlativa)) {
                pendientes.add(correlativa.getNombre() + " (falta el final aprobado)");
            }
        }
    }

    /**
     * Agrega las materias del plan dictadas hace {@code cuatrimestresAtras} cuatrimestres o más
     * cuyo final el alumno no aprobó (no repite las que ya figuran como correlativas pendientes).
     */
    protected void faltanFinalesPrevios(Alumno alumno, Materia materia, PlanDeEstudios plan,
                                        int cuatrimestresAtras, List<String> pendientes) {
        int limite = materia.getCuatrimestreAbsoluto() - cuatrimestresAtras;
        if (limite <= 0) {
            return;
        }
        for (Materia m : plan.getMaterias()) {
            if (m.getCuatrimestreAbsoluto() <= limite && !alumno.haAprobadoFinal(m)
                    && !(materia.getCorrelativas().contains(m) && yaListada(m, pendientes))) {
                pendientes.add(m.getNombre() + " (falta el final: es de " + m.getAnio() + "º año, "
                        + m.getCuatrimestre() + "º cuat., " + cuatrimestresAtras + " o más cuatrimestres antes)");
            }
        }
    }

    private boolean yaListada(Materia m, List<String> pendientes) {
        for (String p : pendientes) {
            if (p.startsWith(m.getNombre() + " (falta el final aprobado)")) {
                return true;
            }
        }
        return false;
    }
}
