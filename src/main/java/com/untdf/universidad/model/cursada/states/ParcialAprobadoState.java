package com.untdf.universidad.model.cursada.states;

import com.untdf.universidad.model.cursada.Cursada;
import com.untdf.universidad.model.cursada.CursadaState;

public class ParcialAprobadoState implements CursadaState {

    @Override
    public void evaluarParcial(Cursada cursada, int nota) {
        throw new IllegalStateException("El parcial ya fue aprobado.");
    }

    @Override
    public void finalizarCursada(Cursada cursada, boolean apruebaCursada, boolean promociona) {
        if (promociona) {
            if (!cursada.getMateria().esPromocionable()) {
                throw new IllegalStateException("La materia " + cursada.getMateria().getNombre()
                        + " no tiene régimen de promoción.");
            }
            cursada.setEstado(new PromocionadaState());
        } else if (apruebaCursada) {
            cursada.setEstado(new CursadaAprobadaState());
        } else {
            cursada.setEstado(new CursadaDesaprobadaState());
        }
    }

    @Override
    public void rendirFinal(Cursada cursada, int nota) {
        throw new IllegalStateException("Debe finalizar la cursada antes de rendir el examen final.");
    }

    @Override
    public String getNombre() {
        return "ParcialAprobado";
    }

    @Override
    public boolean permiteReinscripcion() {
        return false;
    }
}
