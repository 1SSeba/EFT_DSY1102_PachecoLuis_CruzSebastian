package org.example.modelo;

public final class Validar {
    private Validar() {}
    public static String texto(String valor, int longitud, String campo) {
        return texto(valor, longitud, longitud, campo);
    }
    public static String texto(String valor, int min, int max, String campo) {
        String limpio = valor == null ? "" : valor.strip();
        if (min == max && limpio.length() != min)
            throw new IllegalArgumentException(campo + " debe tener exactamente " + min + " caracteres.");
        if (limpio.length() < min || limpio.length() > max)
            throw new IllegalArgumentException(campo + " debe tener entre " + min + " y " + max + " caracteres.");
        return limpio;
    }
    public static int rango(int valor, int min, int max, String campo) {
        if (valor < min || valor > max)
            throw new IllegalArgumentException(campo + " debe estar entre " + min + " y " + max + ".");
        return valor;
    }
    public static <T> T obligatorio(T valor, String campo) {
        if (valor == null) throw new IllegalArgumentException("Seleccione " + campo + ".");
        return valor;
    }
}
