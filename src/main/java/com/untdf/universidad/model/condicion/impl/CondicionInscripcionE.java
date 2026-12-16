package com.untdf.universidad.model.condicion.impl;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcionBase;

import java.util.ArrayList;
import java.util.List;

public class CondicionInscripcionE extends CondicionInscripcionBase {
    @Override
    public List<String> requisitosPendientes(Alumno alumno, Materia materia, PlanDeEstudios plan) {
        // Finales de correlativas aprobados + finales de todas las materias de 3 cuatrimestres previos
        List<String> pendientes = new ArrayList<>();
        faltanFinalesDeCorrelativas(alumno, materia, pendientes);
        faltanFinalesPrevios(alumno, materia, plan, 3, pendientes);
        return pendientes;
    }

    @Override
    public String getNombre() {
        return "Condición E (Finales correlativas + Finales de 3 cuatrimestres previos)";
    }
}
