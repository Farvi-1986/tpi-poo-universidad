package com.untdf.universidad.model.cursada;

public interface CursadaState {
    void evaluarParcial(Cursada cursada, int nota);
    void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona);
    void rendirFinal(Cursada cursada, int nota);
    String getNombre();

    /** Indica si, en este estado, el alumno puede volver a inscribirse a la materia (recursar). */
    boolean permiteReinscripcion();
}
