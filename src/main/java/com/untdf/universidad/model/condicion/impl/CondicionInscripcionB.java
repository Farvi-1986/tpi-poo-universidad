package com.untdf.universidad.model.condicion.impl;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.PlanDeEstudios;
import com.untdf.universidad.model.condicion.CondicionInscripcionBase;

import java.util.ArrayList;
import java.util.List;

public class CondicionInscripcionB extends CondicionInscripcionBase {
    @Override
    public List<String> requisitosPendientes(Alumno alumno, Materia materia, PlanDeEstudios plan) {
        // Aprobó los finales de las correlativas
        List<String> pendientes = new ArrayList<>();
        faltanFinalesDeCorrelativas(alumno, materia, pendientes);
        return pendientes;
    }

    @Override
    public String getNombre() {
        return "Condición B (Finales de correlativas aprobados)";
    }
}
