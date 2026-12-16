package org.example.modelo;

import java.util.Locale;

public class Cliente {
    private final String rut;
    private final String nombre;
    private final String telefono;
    private final String correo;

    public Cliente(String rut, String nombre, String telefono, String correo) {
        this.rut = validarRut(rut);
        this.nombre = Validar.texto(nombre, 3, 60, "Nombre");
        this.telefono = validarTelefono(telefono);
        this.correo = validarCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    private static String validarRut(String rut) {
        String rutLimpio = Validar.texto(rut, 9, 10, "RUT").toUpperCase(Locale.ROOT);
        if (!rutLimpio.matches("[1-9][0-9]{6,7}-[0-9K]")) {
            throw new IllegalArgumentException("Ingrese el RUT sin puntos y con guion, por ejemplo 12345678-5.");
        }

        int posicionGuion = rutLimpio.indexOf('-');
        String numero = rutLimpio.substring(0, posicionGuion);
        String digitoIngresado = rutLimpio.substring(posicionGuion + 1);
        if (!digitoIngresado.equals(calcularDigitoVerificador(numero))) {
            throw new IllegalArgumentException("El dígito verificador del RUT es incorrecto.");
        }
        return rutLimpio;
    }

    private static String calcularDigitoVerificador(String numero) {
        int suma = 0;
        int factor = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = Character.digit(numero.charAt(i), 10);
            suma += digito * factor;
            factor++;
            if (factor == 8) {
                factor = 2;
            }
        }
        int resultado = 11 - suma % 11;
        if (resultado == 11) {
            return "0";
        }
        if (resultado == 10) {
            return "K";
        }
        return String.valueOf(resultado);
    }

    private static String validarTelefono(String telefono) {
        String telefonoLimpio = Validar.texto(telefono, 9, "Teléfono");
        if (!telefonoLimpio.matches("9[0-9]{8}")) {
            throw new IllegalArgumentException("El teléfono debe comenzar con 9 y tener 9 dígitos.");
        }
        return telefonoLimpio;
    }

    private static String validarCorreo(String correo) {
        String correoLimpio = Validar.texto(correo, 5, 254, "Correo");
        String formatoCorreo = "[^\\s@]+@(?:[A-Za-z0-9-]+\\.)+[A-Za-z]{2,}";
        if (!correoLimpio.matches(formatoCorreo)) {
            throw new IllegalArgumentException("Ingrese un correo como usuario@dominio.cl.");
        }
        return correoLimpio;
    }

    @Override
    public String toString() {
        return nombre + " · " + rut;
    }
}
