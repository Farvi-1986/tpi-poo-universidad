package com.untdf.universidad.model.condicion;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;

import java.util.List;

/**
 * Strategy: regla que decide si un alumno puede inscribirse a una materia del plan.
 */
public interface CondicionInscripcion {

    /**
     * Requisitos que el alumno todavía no cumple para inscribirse a la materia,
     * en texto para mostrar al usuario. Lista vacía = puede inscribirse.
     */
    List<String> requisitosPendientes(Alumno alumno, Materia materia, PlanDeEstudios plan);

    /** El alumno cumple la condición si no le queda ningún requisito pendiente. */
    default boolean evaluar(Alumno alumno, Materia materia, PlanDeEstudios plan) {
        return requisitosPendientes(alumno, materia, plan).isEmpty();
    }

    String getNombre();
}
