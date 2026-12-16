package com.untdf.universidad.model.condicion.impl;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcionBase;

import java.util.ArrayList;
import java.util.List;

public class CondicionInscripcionD extends CondicionInscripcionBase {
    @Override
    public List<String> requisitosPendientes(Alumno alumno, Materia materia, PlanDeEstudios plan) {
        // Cursadas de correlativas aprobadas + finales de todas las materias de 3 cuatrimestres previos
        List<String> pendientes = new ArrayList<>();
        faltanCursadasDeCorrelativas(alumno, materia, pendientes);
        faltanFinalesPrevios(alumno, materia, plan, 3, pendientes);
        return pendientes;
    }

    @Override
    public String getNombre() {
        return "Condición D (Cursadas correlativas + Finales de 3 cuatrimestres previos)";
    }
}
