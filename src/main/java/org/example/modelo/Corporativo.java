package org.example.modelo;

import java.time.LocalDate;

public class Corporativo extends Evento implements ConAbono {
    public enum Servicio {
        Coffee_break(6000), Almuerzo(11000), Cóctel(9000);
        private final int tarifa;
        Servicio(int tarifa) { this.tarifa = tarifa; }
        @Override public String toString() { return name().replace('_', ' '); }
    }
    private final Servicio servicio;
    private final int horas;
    public Corporativo(String codigo, LocalDate fecha, int invitados, String lugar, Estado estado, Cliente cliente,
            Servicio servicio, int horas) {
        super(codigo, fecha, invitados, lugar, estado, cliente, Tipo.Corporativo);
        this.servicio = Validar.obligatorio(servicio, "el tipo de servicio");
        this.horas = Validar.rango(horas, 1, 12, "Las horas del evento corporativo");
    }
    public Servicio getServicio() { return servicio; }
    public int getHoras() { return horas; }
    @Override public int calcularCosto() { return getInvitados() * servicio.tarifa + horas * 15000; }
    @Override public double calcularAbono() { return calcularCosto() * 0.30; }
}
