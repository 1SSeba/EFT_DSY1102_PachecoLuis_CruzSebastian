package org.example.modelo;

public enum Estado {
    Cotizado, En_proceso, Confirmado, Realizado, Pagado;
    @Override public String toString() { return name().replace('_', ' '); }
}
