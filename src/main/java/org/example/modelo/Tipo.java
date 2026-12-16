package org.example.modelo;

public enum Tipo {
    Matrimonio("MAT"), Cumpleaños("CUM"), Corporativo("COR");
    private final String prefijo;
    Tipo(String prefijo) { this.prefijo = prefijo; }
    public String getPrefijo() { return prefijo; }
}
