package com.untdf.universidad.model;

import com.untdf.universidad.model.condicion.CondicionInscripcion;
import java.util.*;

public class PlanDeEstudios {
    private final List<Materia> materias;
    private int cantMinimaOptativas;
    // Strategy: la condición de inscripción es propia del plan y aplica a todas sus materias
    private CondicionInscripcion condicionInscripcion;

    private PlanDeEstudios(List<Materia> materias, int cantMinimaOptativas, CondicionInscripcion condicionInscripcion) {
        this.materias = new ArrayList<>(materias);
        ordenarMaterias();
        this.cantMinimaOptativas = cantMinimaOptativas;
        this.condicionInscripcion = condicionInscripcion;
    }

    public List<Materia> getMaterias() {
        return Collections.unmodifiableList(materias);
    }

    private void ordenarMaterias() {
        materias.sort(Comparator.comparingInt(Materia::getAnio)
                                .thenComparingInt(Materia::getCuatrimestre));
    }

    /** Materias del plan que tienen a la materia dada como correlativa. */
    public List<Materia> getMateriasQueRequieren(Materia materia) {
        List<Materia> resultado = new ArrayList<>();
        for (Materia m : materias) {
            if (m.getCorrelativas().contains(materia)) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    /** Agrega una materia nueva al plan con sus correlativas (que deben ser materias del plan). */
    public void agregarMateria(Materia materia, List<Materia> correlativas) {
        if (buscarMateriaPorCodigo(materia.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una materia con el código " + materia.getCodigo() + " en el plan.");
        }
        for (Materia corr : correlativas) {
            if (!materias.contains(corr)) {
                throw new IllegalArgumentException("La correlativa " + corr.getCodigo() + " no pertenece al plan.");
            }
            materia.agregarCorrelativa(corr);
        }
        materias.add(materia);
        ordenarMaterias();
    }

    /**
     * Modifica una materia del plan. Valida todo antes de aplicar:
     * código único, correlativas anteriores, materias que la requieren posteriores
     * y que el mínimo de optativas se siga pudiendo cumplir.
     */
    public void modificarMateria(Materia materia, String codigo, String nombre, int anio, int cuatrimestre,
                                 boolean esOptativa, boolean promocionable, List<Materia> correlativas) {
        if (!materias.contains(materia)) {
            throw new IllegalArgumentException("La materia no pertenece al plan.");
        }
        if (codigo == null || codigo.isBlank() || nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El código y el nombre de la materia son obligatorios.");
        }
        Materia otra = buscarMateriaPorCodigo(codigo);
        if (otra != null && otra != materia) {
            throw new IllegalArgumentException("Ya existe una materia con el código " + codigo + " en el plan.");
        }
        if (anio < 1 || cuatrimestre < 1 || cuatrimestre > 2) {
            throw new IllegalArgumentException("Año o cuatrimestre inválido.");
        }
        int posicion = Materia.cuatrimestreAbsoluto(anio, cuatrimestre);
        for (Materia corr : correlativas) {
            if (corr == materia) {
                throw new IllegalArgumentException("Una materia no puede ser correlativa de sí misma.");
            }
            if (corr.getCuatrimestreAbsoluto() >= posicion) {
                throw new IllegalArgumentException("La correlativa " + corr.getNombre()
                        + " debe dictarse en un cuatrimestre anterior a " + anio + "º año, " + cuatrimestre + "º cuat.");
            }
        }
        for (Materia dependiente : getMateriasQueRequieren(materia)) {
            if (dependiente.getCuatrimestreAbsoluto() <= posicion) {
                throw new IllegalArgumentException("No se puede mover a " + anio + "º año, " + cuatrimestre
                        + "º cuat.: " + dependiente.getNombre() + " la tiene como correlativa y se dicta antes o al mismo tiempo.");
            }
        }
        if (materia.esOptativa() && !esOptativa && getCantidadOptativas() - 1 < cantMinimaOptativas) {
            throw new IllegalArgumentException("No se puede pasar a obligatoria: el plan exige " + cantMinimaOptativas
                    + " optativa(s) y quedaría con " + (getCantidadOptativas() - 1) + ". Baje antes el mínimo.");
        }

        materia.setCodigo(codigo);
        materia.setNombre(nombre);
        materia.setAnioYCuatrimestre(anio, cuatrimestre);
        materia.setEsOptativa(esOptativa);
        materia.setPromocionable(promocionable);
        for (Materia corr : new ArrayList<>(materia.getCorrelativas())) {
            materia.quitarCorrelativa(corr);
        }
        for (Materia corr : correlativas) {
            materia.agregarCorrelativa(corr);
        }
        ordenarMaterias();
    }

    /** Quita una materia del plan y la elimina de las correlativas de las demás. */
    public void quitarMateria(Materia materia) {
        if (!materias.contains(materia)) {
            throw new IllegalArgumentException("La materia no pertenece al plan.");
        }
        if (materia.esOptativa() && getCantidadOptativas() - 1 < cantMinimaOptativas) {
            throw new IllegalArgumentException("No se puede eliminar la optativa: el plan exige " + cantMinimaOptativas
                    + " optativa(s) y quedaría con " + (getCantidadOptativas() - 1) + ". Baje antes el mínimo.");
        }
        for (Materia m : materias) {
            m.quitarCorrelativa(materia);
        }
        materias.remove(materia);
    }

    public int getCantMinimaOptativas() {
        return cantMinimaOptativas;
    }

    public CondicionInscripcion getCondicionInscripcion() {
        return condicionInscripcion;
    }

    /** Cantidad de materias optativas que ofrece el plan. */
    public int getCantidadOptativas() {
        int cantidad = 0;
        for (Materia m : materias) {
            if (m.esOptativa()) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /** Lanza una excepción si el mínimo de optativas exigido no se puede cumplir con las optativas del plan. */
    public void validarMinimoOptativas(int cantMinimaOptativas) {
        if (cantMinimaOptativas < 0) {
            throw new IllegalArgumentException("La cantidad mínima de optativas no puede ser negativa.");
        }
        int disponibles = getCantidadOptativas();
        if (cantMinimaOptativas > disponibles) {
            throw new IllegalArgumentException("El plan tiene " + disponibles + " optativa(s); el mínimo exigido ("
                    + cantMinimaOptativas + ") no puede ser mayor.");
        }
    }

    public void setCantMinimaOptativas(int cantMinimaOptativas) {
        validarMinimoOptativas(cantMinimaOptativas);
        this.cantMinimaOptativas = cantMinimaOptativas;
    }

    /** Strategy: permite cambiar en tiempo de ejecución la condición de inscripción del plan. */
    public void setCondicionInscripcion(CondicionInscripcion condicionInscripcion) {
        if (condicionInscripcion == null) {
            throw new IllegalArgumentException("La condición de inscripción no puede ser nula.");
        }
        this.condicionInscripcion = condicionInscripcion;
    }

    /**
     * Indica si el alumno cumple la condición de inscripción del plan para cursar la materia.
     * Delega en la estrategia configurada (CondicionInscripcion A-E).
     */
    public boolean cumpleCondicionInscripcion(Alumno alumno, Materia materia) {
        return condicionInscripcion.evaluar(alumno, materia, this);
    }

    public List<Materia> getMateriasObligatorias() {
        List<Materia> obligatorias = new ArrayList<>();
        for (Materia m : materias) {
            if (!m.esOptativa()) {
                obligatorias.add(m);
            }
        }
        return obligatorias;
    }

    public List<Materia> getMateriasOptativas() {
        List<Materia> optativas = new ArrayList<>();
        for (Materia m : materias) {
            if (m.esOptativa()) {
                optativas.add(m);
            }
        }
        return optativas;
    }

    public Materia buscarMateriaPorCodigo(String codigo) {
        for (Materia m : materias) {
            if (m.getCodigo().equals(codigo)) {
                return m;
            }
        }
        return null;
    }

    // Builder (patrón de diseño): arma el plan paso a paso
    public static class Builder {
        private final List<Materia> materias = new ArrayList<>();
        private int cantMinimaOptativas = 0;
        private CondicionInscripcion condicionInscripcion;

        public Builder cantMinimaOptativas(int cantMinimaOptativas) {
            this.cantMinimaOptativas = cantMinimaOptativas;
            return this;
        }

        public Builder condicionInscripcion(CondicionInscripcion condicionInscripcion) {
            this.condicionInscripcion = condicionInscripcion;
            return this;
        }

        public Builder agregarMateriaObligatoria(String codigo, String nombre, int anio, int cuatrimestre) {
            Materia m = new Materia(codigo, nombre, anio, cuatrimestre, false);
            materias.add(m);
            return this;
        }

        public Builder agregarMateriaOptativa(String codigo, String nombre, int anio, int cuatrimestre) {
            Materia m = new Materia(codigo, nombre, anio, cuatrimestre, true);
            materias.add(m);
            return this;
        }

        /** Marca materias ya agregadas como promocionables (régimen de promoción). */
        public Builder marcarPromocionable(String... codigos) {
            for (String codigo : codigos) {
                Materia materia = buscarMateria(codigo);
                if (materia == null) {
                    throw new IllegalArgumentException("No existe la materia con código: " + codigo);
                }
                materia.setPromocionable(true);
            }
            return this;
        }

        public Builder agregarCorrelativa(String codigoMateria, String codigoCorrelativa) {
            Materia materia = buscarMateria(codigoMateria);
            Materia correlativa = buscarMateria(codigoCorrelativa);
            if (materia == null) {
                throw new IllegalArgumentException("No existe la materia con código: " + codigoMateria);
            }
            if (correlativa == null) {
                throw new IllegalArgumentException("No existe la correlativa con código: " + codigoCorrelativa);
            }
            materia.agregarCorrelativa(correlativa);
            return this;
        }

        private Materia buscarMateria(String codigo) {
            for (Materia m : materias) {
                if (m.getCodigo().equals(codigo)) {
                    return m;
                }
            }
            return null;
        }

        public PlanDeEstudios build() {
            if (condicionInscripcion == null) {
                throw new IllegalStateException("Debe configurar la condición de inscripción del plan de estudios.");
            }
            return new PlanDeEstudios(materias, cantMinimaOptativas, condicionInscripcion);
        }
    }
}
