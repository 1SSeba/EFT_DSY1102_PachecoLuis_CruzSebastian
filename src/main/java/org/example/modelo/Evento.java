package org.example.modelo;

import java.time.LocalDate;

public abstract class Evento {
    private final String codigo;
    private final LocalDate fecha;
    private final int invitados;
    private final String lugar;
    private final Estado estado;
    private final Cliente cliente;
    private final Tipo tipo;

    protected Evento(String codigo, LocalDate fecha, int invitados, String lugar, Estado estado, Cliente cliente, Tipo tipo) {
        if (codigo == null || !codigo.matches(tipo.getPrefijo() + "-[0-9]{4}")) {
            throw new IllegalArgumentException("El identificador debe tener el formato " + tipo.getPrefijo() + "-0000.");
        }
        this.codigo = codigo;
        this.fecha = Validar.obligatorio(fecha, "la fecha del evento");
        this.invitados = Validar.rango(invitados, 10, 500, "La cantidad de invitados");
        this.lugar = Validar.texto(lugar, 5, 80, "Lugar");
        this.estado = Validar.obligatorio(estado, "el estado");
        this.cliente = Validar.obligatorio(cliente, "un cliente");
        this.tipo = tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getInvitados() {
        return invitados;
    }

    public String getLugar() {
        return lugar;
    }

    public Estado getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public abstract int calcularCosto();
}
