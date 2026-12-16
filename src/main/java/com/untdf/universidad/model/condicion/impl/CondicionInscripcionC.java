package com.untdf.universidad.model.condicion.impl;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcionBase;

import java.util.ArrayList;
import java.util.List;

public class CondicionInscripcionC extends CondicionInscripcionBase {
    @Override
    public List<String> requisitosPendientes(Alumno alumno, Materia materia, PlanDeEstudios plan) {
        // Cursadas de correlativas aprobadas + finales de todas las materias de 5 cuatrimestres previos
        List<String> pendientes = new ArrayList<>();
        faltanCursadasDeCorrelativas(alumno, materia, pendientes);
        faltanFinalesPrevios(alumno, materia, plan, 5, pendientes);
        return pendientes;
    }

    @Override
    public String getNombre() {
        return "Condición C (Cursadas correlativas + Finales de 5 cuatrimestres previos)";
    }
}
