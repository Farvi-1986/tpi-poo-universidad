package com.untdf.universidad.model.cursada;

import com.untdf.universidad.model.Alumno;
import com.untdf.universidad.model.Materia;
import com.untdf.universidad.model.cursada.states.InscriptoState;

public class Cursada {
    private final Alumno alumno;
    private final Materia materia;
    private final int anio;
    private final int cuatrimestre;
    
    private CursadaState estado;
    private int notaParcial = -1;
    private int notaFinal = -1;

    public Cursada(Alumno alumno, Materia materia, int anio, int cuatrimestre) {
        this.alumno = alumno;
        this.materia = materia;
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
        this.estado = new InscriptoState();
    }

    public Alumno getAlumno() {
        return alumno;
    }

    public Materia getMateria() {
        return materia;
    }

    public int getAnio() {
        return anio;
    }

    public int getCuatrimestre() {
        return cuatrimestre;
    }

    public CursadaState getEstado() {
        return estado;
    }

    public void setEstado(CursadaState estado) {
        this.estado = estado;
    }

    public int getNotaParcial() {
        return notaParcial;
    }

    public void setNotaParcial(int notaParcial) {
        this.notaParcial = notaParcial;
    }

    public int getNotaFinal() {
        return notaFinal;
    }

    public void setNotaFinal(int notaFinal) {
        this.notaFinal = notaFinal;
    }

    public void evaluarParcial(int nota) {
        estado.evaluarParcial(this, nota);
    }

    public void finalizarCursada(boolean apruebaCursada, boolean promociona) {
        estado.finalizarCursada(this, apruebaCursada, promociona);
    }

    public void rendirFinal(int nota) {
        estado.rendirFinal(this, nota);
    }

    /** Delegado en el estado: si la cursada terminó desaprobada se puede recursar. */
    public boolean permiteReinscripcion() {
        return estado.permiteReinscripcion();
    }

    public boolean isCursadaAprobada() {
        return "CursadaAprobada".equals(estado.getNombre()) || "Promocionada".equals(estado.getNombre());
    }

    public boolean isFinalAprobado() {
        if ("Promocionada".equals(estado.getNombre())) {
            return true;
        }
        if ("CursadaAprobada".equals(estado.getNombre())) {
            return notaFinal >= 4;
        }
        return false;
    }

    @Override
    public String toString() {
        return materia.getNombre() + " (" + anio + "-" + cuatrimestre + "C) - Estado: " + estado.getNombre() + 
               (notaParcial >= 0 ? " (Parcial: " + notaParcial + ")" : "") + 
               (notaFinal >= 0 ? " (Final: " + notaFinal + ")" : "");
    }
}
