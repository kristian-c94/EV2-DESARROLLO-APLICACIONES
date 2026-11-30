package com.duoc.maderasapi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad JPA: cada objeto Madera es una fila de la tabla "maderas"
@Entity
@Table(name = "maderas")
public class Madera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // la BD asigna el id automáticamente
    private Long id;

    private String nombre;
    private String tipo;
    private String descripcion;

    // JPA necesita un constructor vacío
    public Madera() {
    }

    public Madera(String nombre, String tipo, String descripcion) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
