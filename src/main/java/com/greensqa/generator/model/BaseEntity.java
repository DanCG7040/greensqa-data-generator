package com.greensqa.generator.model;

/**
 * PILAR: ABSTRACCIÓN
 * Clase abstracta que define el contrato base para todas las entidades del sistema.
 * Ninguna clase externa puede instanciar esta clase directamente.
 */
public abstract class BaseEntity {

    protected int id;

    public abstract String getEntityType();

    public abstract boolean isValid();

    public abstract String toCsvRow();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return "[" + getEntityType() + " #" + id + "]";
    }
}
