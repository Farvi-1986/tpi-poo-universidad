package com.untdf.universidad.model;

import java.util.ArrayList;
import java.util.List;

public class Materia {
    private String codigo;
    private String nombre;
    private int anio;
    private int cuatrimestre; // 1 o 2
    private boolean esOptativa;
    // Régimen de promoción: solo algunas materias lo tienen (consigna)
    private boolean promocionable;
    private final List<Materia> correlativas;

    public Materia(String codigo, String nombre, int anio, int cuatrimestre, boolean esOptativa) {
        validarAnioYCuatrimestre(anio, cuatrimestre);
        this.codigo = codigo;
        this.nombre = nombre;
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
        this.esOptativa = esOptativa;
        this.correlativas = new ArrayList<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAnio() {
        return anio;
    }

    public int getCuatrimestre() {
        return cuatrimestre;
    }

    public int getCuatrimestreAbsoluto() {
        return cuatrimestreAbsoluto(anio, cuatrimestre);
    }

    public boolean esOptativa() {
        return esOptativa;
    }

    public boolean esPromocionable() {
        return promocionable;
    }

    public void setPromocionable(boolean promocionable) {
        this.promocionable = promocionable;
    }

    public List<Materia> getCorrelativas() {
        return correlativas;
    }

    /** Calcula el cuatrimestre absoluto para un año y cuatrimestre dados. */
    public static int cuatrimestreAbsoluto(int anio, int cuatrimestre) {
        return (anio - 1) * 2 + cuatrimestre;
    }

    private static void validarAnioYCuatrimestre(int anio, int cuatrimestre) {
        if (cuatrimestre < 1 || cuatrimestre > 2) {
            throw new IllegalArgumentException("El cuatrimestre debe ser 1 o 2.");
        }
        if (anio < 1) {
            throw new IllegalArgumentException("El año debe ser mayor o igual a 1.");
        }
    }

    /**
     * Agrega una correlativa. Debe ser otra materia y dictarse en un cuatrimestre anterior;
     * si no, ningún alumno podría cumplirla a tiempo.
     */
    public void agregarCorrelativa(Materia materia) {
        if (materia == this || materia.getCodigo().equals(codigo)) {
            throw new IllegalArgumentException("Una materia no puede ser correlativa de sí misma.");
        }
        if (materia.getCuatrimestreAbsoluto() >= getCuatrimestreAbsoluto()) {
            throw new IllegalArgumentException("La correlativa " + materia.getNombre() + " (" + materia.getAnio()
                    + "º año, " + materia.getCuatrimestre() + "º cuat.) debe dictarse antes que " + nombre
                    + " (" + anio + "º año, " + cuatrimestre + "º cuat.).");
        }
        if (!correlativas.contains(materia)) {
            correlativas.add(materia);
        }
    }

    public void quitarCorrelativa(Materia materia) {
        correlativas.remove(materia);
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la materia no puede estar vacío.");
        }
        this.codigo = codigo;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la materia no puede estar vacío.");
        }
        this.nombre = nombre;
    }

    public void setAnioYCuatrimestre(int anio, int cuatrimestre) {
        validarAnioYCuatrimestre(anio, cuatrimestre);
        this.anio = anio;
        this.cuatrimestre = cuatrimestre;
    }

    public void setEsOptativa(boolean esOptativa) {
        this.esOptativa = esOptativa;
    }


    @Override
    public String toString() {
        return nombre + " (" + (esOptativa ? "Optativa" : "Obligatoria") + " - " + anio + "º Año, " + cuatrimestre + "º Cuat.)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Materia materia = (Materia) o;
        return codigo.equals(materia.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}
