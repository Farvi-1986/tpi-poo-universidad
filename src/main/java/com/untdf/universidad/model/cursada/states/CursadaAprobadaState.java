package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class CursadaAprobadaState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        throw new IllegalStateException("La cursada ya finalizó con éxito.");
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        throw new IllegalStateException("La cursada ya finalizó con éxito.");
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        if (nota < 1 || nota > 10) {
            throw new IllegalArgumentException("La nota del final debe estar entre 1 y 10");
        }
        cursada.setNotaFinal(nota);
    }

    @Override
    public String getNombre() {
        return "CursadaAprobada";
    }

    @Override
    public boolean permiteReinscripcion() {
        return false;
    }
}
