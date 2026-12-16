package com.untdf.universidad.model;

public class Carrera {
    private final String codigo;
    private String nombre;
    private final PlanDeEstudios planDeEstudios;

    public Carrera(String codigo, String nombre, PlanDeEstudios planDeEstudios) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.planDeEstudios = planDeEstudios;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la carrera no puede estar vacío.");
        }
        this.nombre = nombre;
    }

    public PlanDeEstudios getPlanDeEstudios() {
        return planDeEstudios;
    }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Carrera carrera = (Carrera) o;
        return codigo.equals(carrera.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}
