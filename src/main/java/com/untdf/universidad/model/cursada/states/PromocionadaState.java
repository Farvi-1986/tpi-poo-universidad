package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class PromocionadaState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        throw new IllegalStateException("La materia ya fue promocionada.");
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        throw new IllegalStateException("La materia ya fue promocionada.");
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        throw new IllegalStateException("La materia fue aprobada por promoción y no requiere rendir examen final.");
    }

    @Override
    public String getNombre() {
        return "Promocionada";
    }

    @Override
    public boolean permiteReinscripcion() {
        return false;
    }
}
