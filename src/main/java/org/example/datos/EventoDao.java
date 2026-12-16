package org.example.datos;

import java.util.List;
import org.example.modelo.*;

public interface EventoDao {
    List<Evento> listarTodos() throws PersistenciaException;
    List<Cliente> listarClientes() throws PersistenciaException;
    void insertar(Evento evento, boolean nuevoCliente) throws PersistenciaException;
    void actualizar(Evento evento, boolean nuevoCliente) throws PersistenciaException;
    void eliminar(String codigo) throws PersistenciaException;
}
