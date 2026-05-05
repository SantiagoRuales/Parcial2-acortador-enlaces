package com.parcial.acortador.domain.exception;


public class LinkNotFoundException extends RuntimeException {

    private final String shortCode;

    public LinkNotFoundException(String shortCode) {
        super("No se encontró ningún enlace con el código: '" + shortCode + "'");
        this.shortCode = shortCode;
    }

    public String getShortCode() { return shortCode; }
}
