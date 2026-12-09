package com.veterinaria.clinica.mapper;

final class Textos {

    private Textos() {
    }

    /** Recorta espacios y convierte el texto vacio en null para los campos opcionales. */
    static String limpiar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }
}
