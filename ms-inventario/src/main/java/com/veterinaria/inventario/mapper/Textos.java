package com.veterinaria.inventario.mapper;

final class Textos {

    private Textos() {
    }

    static String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
