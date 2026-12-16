package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class ParcialDesaprobadoState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        throw new IllegalStateException("El parcial ya fue desaprobado.");
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        // Al haber desaprobado el parcial, la cursada queda desaprobada sí o sí.
        cursada.setEstado(new CursadaDesaprobadaState());
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        throw new IllegalStateException("No se puede rendir final si desaprobó el parcial.");
    }

    @Override
    public String getNombre() {
        return "ParcialDesaprobado";
    }

    @Override
    public boolean permiteReinscripcion() {
        return true;
    }
}
