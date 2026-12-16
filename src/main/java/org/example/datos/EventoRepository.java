package org.example.datos;

import java.time.LocalDate;
import java.util.List;
import org.example.modelo.*;

public final class EventoRepository {
    private final EventoDao dao;
    public EventoRepository(EventoDao dao) { this.dao = dao; }
    public List<Evento> listarTodos() throws PersistenciaException { return dao.listarTodos(); }
    public List<Cliente> listarClientes() throws PersistenciaException { return dao.listarClientes(); }

    public void insertar(Evento evento, boolean nuevoCliente) throws PersistenciaException {
        validarFecha(evento);
        if (evento.getEstado() != Estado.Cotizado) {
            throw new IllegalArgumentException("Un evento nuevo se registra como Cotizado.");
        }
        dao.insertar(evento, nuevoCliente);
    }

    public void actualizar(Evento evento, boolean nuevoCliente) throws PersistenciaException {
        dao.actualizar(evento, nuevoCliente);
    }

    private void validarFecha(Evento evento) {
        if (evento.getFecha().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha debe ser hoy o posterior.");
        }
    }
    public void eliminar(String codigo) throws PersistenciaException { dao.eliminar(codigo); }
}
