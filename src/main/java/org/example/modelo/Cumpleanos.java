package org.example.modelo;

import java.time.LocalDate;

public class Cumpleanos extends Evento {
    public enum Tema { Infantil, Adulto }
    private final Tema tema;
    private final boolean animacion;
    public Cumpleanos(String codigo, LocalDate fecha, int invitados, String lugar, Estado estado, Cliente cliente,
            Tema tema, boolean animacion) {
        super(codigo, fecha, invitados, lugar, estado, cliente, Tipo.Cumpleaños);
        this.tema = Validar.obligatorio(tema, "el tema");
        this.animacion = animacion;
    }
    public Tema getTema() { return tema; }
    public boolean isAnimacion() { return animacion; }
    @Override public int calcularCosto() {
        int precioPorPersona = 10000;
        if (tema == Tema.Adulto) {
            precioPorPersona = 14000;
        }
        int costo = getInvitados() * precioPorPersona;
        if (animacion) {
            costo += 60000;
        }
        return costo;
    }
}
