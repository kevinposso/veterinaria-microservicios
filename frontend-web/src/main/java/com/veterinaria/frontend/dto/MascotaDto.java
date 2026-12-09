package com.veterinaria.frontend.dto;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.format.annotation.DateTimeFormat;

public class MascotaDto {

    private Long id;
    private String nombre;
    private String especie;
    private String raza;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;

    private String nombrePropietario;
    private String telefonoPropietario;

    /** Edad legible calculada a partir de la fecha de nacimiento. */
    public String getEdad() {
        if (fechaNacimiento == null) {
            return "—";
        }
        Period periodo = Period.between(fechaNacimiento, LocalDate.now());
        if (periodo.getYears() > 0) {
            return periodo.getYears() + (periodo.getYears() == 1 ? " año" : " años");
        }
        if (periodo.getMonths() > 0) {
            return periodo.getMonths() + (periodo.getMonths() == 1 ? " mes" : " meses");
        }
        return "Menos de un mes";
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

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getNombrePropietario() {
        return nombrePropietario;
    }

    public void setNombrePropietario(String nombrePropietario) {
        this.nombrePropietario = nombrePropietario;
    }

    public String getTelefonoPropietario() {
        return telefonoPropietario;
    }

    public void setTelefonoPropietario(String telefonoPropietario) {
        this.telefonoPropietario = telefonoPropietario;
    }
}
