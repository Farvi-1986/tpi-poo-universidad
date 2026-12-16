package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class InscriptoState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        if (nota < 1 || nota > 10) {
            throw new IllegalArgumentException("La nota debe estar entre 1 y 10");
        }
        cursada.setNotaParcial(nota);
        if (nota >= 4) {
            cursada.setEstado(new ParcialAprobadoState());
        } else {
            cursada.setEstado(new ParcialDesaprobadoState());
        }
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        throw new IllegalStateException("Debe registrar la nota del parcial antes de finalizar la cursada.");
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        throw new IllegalStateException("No se puede rendir el examen final en estado Inscripto.");
    }

    @Override
    public String getNombre() {
        return "Inscripto";
    }

    @Override
    public boolean permiteReinscripcion() {
        return false;
    }
}
