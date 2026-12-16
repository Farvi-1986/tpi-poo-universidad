package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class CursadaDesaprobadaState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        throw new IllegalStateException("La cursada está desaprobada. Debe recursar.");
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        throw new IllegalStateException("La cursada está desaprobada. Debe recursar.");
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        throw new IllegalStateException("La cursada está desaprobada. No se puede rendir examen final. Debe recursar.");
    }

    @Override
    public String getNombre() {
        return "CursadaDesaprobada";
    }

    @Override
    public boolean permiteReinscripcion() {
        return true;
    }
}
