package org.example.modelo;

import java.time.LocalDate;

public class Matrimonio extends Evento implements ConAbono {
    private final int horas;
    private final boolean torta;
    public Matrimonio(String codigo, LocalDate fecha, int invitados, String lugar, Estado estado, Cliente cliente,
            int horas, boolean torta) {
        super(codigo, fecha, invitados, lugar, estado, cliente, Tipo.Matrimonio);
        this.horas = Validar.rango(horas, 4, 10, "Las horas del matrimonio");
        this.torta = torta;
    }
    public int getHoras() { return horas; }
    public boolean isTorta() { return torta; }
    @Override
    public int calcularCosto() {
        int costo = getInvitados() * 25000 + horas * 20000;
        if (torta) {
            costo += 120000;
        }
        return costo;
    }
    @Override public double calcularAbono() { return calcularCosto() * 0.40; }
}
