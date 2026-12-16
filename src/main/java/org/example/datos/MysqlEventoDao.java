package org.example.datos;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.example.conexion.ConexionBD;
import org.example.modelo.*;

public final class MysqlEventoDao implements EventoDao {
    private Cliente leerCliente(ResultSet fila) throws SQLException {
        return new Cliente(fila.getString("rut"), fila.getString("nombre"), fila.getString("telefono"), fila.getString("correo"));
    }

    @Override
    public List<Cliente> listarClientes() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY nombre, rut";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet fila = consulta.executeQuery()) {
            while (fila.next()) {
                try {
                    lista.add(leerCliente(fila));
                } catch (IllegalArgumentException e) {
                    throw new PersistenciaException("Hay un cliente con datos inválidos. Revisa el RUT " + fila.getString("rut") + ".", e);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron consultar los clientes en MySQL.", e);
        }
        return lista;
    }

    @Override
    public List<Evento> listarTodos() throws PersistenciaException {
        List<Evento> lista = new ArrayList<>();
        String sql = """
            SELECT evento.*, cliente.nombre, cliente.telefono, cliente.correo
            FROM evento
            JOIN cliente ON evento.rut = cliente.rut
            ORDER BY evento.fecha, evento.codigo
            """;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet fila = consulta.executeQuery()) {
            while (fila.next()) {
                try {
                    lista.add(leerEvento(fila));
                } catch (IllegalArgumentException e) {
                    throw new PersistenciaException("Hay datos inválidos en el evento " + fila.getString("codigo") + ".", e);
                }
            }
        } catch (SQLException e) {
            String mensaje = switch (e.getErrorCode()) {
                case 1044, 1045 -> "Acceso denegado. Revisa el usuario, la clave y los permisos de MySQL.";
                case 1049, 1146 -> "Falta la base de datos o una tabla. Ejecuta src/main/resources/sql/esquema.sql en MySQL.";
                default -> e.getSQLState() != null && e.getSQLState().startsWith("08")
                        ? "No se pudo conectar. Comprueba que MySQL esté iniciado y revisa el servidor y el puerto."
                        : "No se pudieron consultar los eventos en MySQL. Revisa el esquema.";
            };
            throw new PersistenciaException(mensaje, e);
        }
        return lista;
    }

    @Override
    public void insertar(Evento evento, boolean nuevoCliente) throws PersistenciaException {
        String sql = """
            INSERT INTO evento (fecha, invitados, lugar, estado, rut, tipo,
                                horas, torta, tema, animacion, servicio, codigo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try {
            guardarEvento(evento, nuevoCliente, sql, false);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el evento en MySQL.", e);
        }
    }

    @Override
    public void actualizar(Evento evento, boolean nuevoCliente) throws PersistenciaException {
        String sql = """
            UPDATE evento
            SET fecha = ?, invitados = ?, lugar = ?, estado = ?, rut = ?, tipo = ?,
                horas = ?, torta = ?, tema = ?, animacion = ?, servicio = ?
            WHERE codigo = ?
            """;

        try {
            guardarEvento(evento, nuevoCliente, sql, true);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el evento en MySQL.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM evento WHERE codigo = ?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, codigo);
            if (consulta.executeUpdate() == 0) {
                throw new IllegalArgumentException("El evento ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el evento en MySQL.", e);
        }
    }

    private Evento leerEvento(ResultSet fila) throws SQLException {
        String codigo = fila.getString("codigo");
        LocalDate fecha = fila.getDate("fecha").toLocalDate();
        int invitados = fila.getInt("invitados");
        String lugar = fila.getString("lugar");
        Estado estado = Estado.valueOf(Validar.obligatorio(fila.getString("estado"), "el estado"));
        Cliente cliente = leerCliente(fila);
        Tipo tipo = Tipo.valueOf(Validar.obligatorio(fila.getString("tipo"), "el tipo de evento"));
        Evento evento;
        if (tipo == Tipo.Matrimonio) {
            evento = new Matrimonio(codigo, fecha, invitados, lugar, estado, cliente,
                fila.getInt("horas"), fila.getBoolean("torta"));
        } else if (tipo == Tipo.Cumpleaños) {
            evento = new Cumpleanos(codigo, fecha, invitados, lugar, estado, cliente,
                Cumpleanos.Tema.valueOf(Validar.obligatorio(fila.getString("tema"), "el tema")), fila.getBoolean("animacion"));
        } else {
            evento = new Corporativo(codigo, fecha, invitados, lugar, estado, cliente,
                Corporativo.Servicio.valueOf(Validar.obligatorio(fila.getString("servicio"), "el servicio")), fila.getInt("horas"));
        }
        return evento;
    }

    private void guardarEvento(Evento evento, boolean nuevoCliente, String sql, boolean editar) throws SQLException {
        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            conexion.setAutoCommit(false);
            try {
                Cliente cliente = evento.getCliente();
                if (nuevoCliente) {
                    insertarCliente(conexion, cliente);
                }
                bloquearCliente(conexion, cliente.getRut());
                if (editar && evento.getFecha().isBefore(LocalDate.now())) {
                    validarFechaAnterior(conexion, evento);
                }
                validarCupo(conexion, cliente.getRut(), evento.getCodigo());
                escribirEvento(conexion, evento, sql);
                conexion.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }

    private void validarFechaAnterior(Connection conexion, Evento evento) throws SQLException {
        String sql = "SELECT fecha FROM evento WHERE codigo = ? FOR UPDATE";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, evento.getCodigo());
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalArgumentException("El evento ya no existe.");
                }
                if (!fila.getDate("fecha").toLocalDate().equals(evento.getFecha())) {
                    throw new IllegalArgumentException("La nueva fecha debe ser hoy o posterior.");
                }
            }
        }
    }

    private void insertarCliente(Connection conexion, Cliente cliente) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement("INSERT INTO cliente(rut,nombre,telefono,correo) VALUES (?,?,?,?)")) {
            consulta.setString(1, cliente.getRut());
            consulta.setString(2, cliente.getNombre());
            consulta.setString(3, cliente.getTelefono());
            consulta.setString(4, cliente.getCorreo());
            if (consulta.executeUpdate() != 1) {
                throw new SQLException("No se insertó exactamente un cliente.");
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new IllegalArgumentException("El RUT ya existe. Seleccione el cliente registrado.", ex);
            }
            throw ex;
        }
    }

    private void bloquearCliente(Connection conexion, String rut) throws SQLException {
        String sql = "SELECT rut FROM cliente WHERE rut = ? FOR UPDATE";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, rut);
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalArgumentException("Seleccione un cliente registrado.");
                }
            }
        }
    }

    private void validarCupo(Connection conexion, String rut, String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM evento WHERE rut = ? AND codigo <> ?";
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, rut);
            consulta.setString(2, codigo);
            try (ResultSet fila = consulta.executeQuery()) {
                fila.next();
                if (fila.getInt(1) >= 4) {
                    throw new IllegalArgumentException("El cliente ya tiene el máximo de 4 eventos.");
                }
            }
        }
    }

    private void escribirEvento(Connection conexion, Evento evento, String sql) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setDate(1, Date.valueOf(evento.getFecha()));
            consulta.setInt(2, evento.getInvitados());
            consulta.setString(3, evento.getLugar());
            consulta.setString(4, evento.getEstado().name());
            consulta.setString(5, evento.getCliente().getRut());
            consulta.setString(6, evento.getTipo().name());
            cargarDetalles(consulta, evento);
            consulta.setString(12, evento.getCodigo());
            if (consulta.executeUpdate() == 0) {
                throw new IllegalArgumentException("El evento ya no existe.");
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ese identificador ya está registrado.", ex);
            }
            throw ex;
        }
    }

    private void cargarDetalles(PreparedStatement consulta, Evento evento) throws SQLException {
        Integer horas = null;
        Boolean torta = null;
        String tema = null;
        Boolean animacion = null;
        String servicio = null;

        if (evento instanceof Matrimonio) {
            Matrimonio matrimonio = (Matrimonio) evento;
            horas = matrimonio.getHoras();
            torta = matrimonio.isTorta();
        } else if (evento instanceof Cumpleanos) {
            Cumpleanos cumpleanos = (Cumpleanos) evento;
            tema = cumpleanos.getTema().name();
            animacion = cumpleanos.isAnimacion();
        } else {
            Corporativo corporativo = (Corporativo) evento;
            horas = corporativo.getHoras();
            servicio = corporativo.getServicio().name();
        }

        consulta.setObject(7, horas, Types.INTEGER);
        consulta.setObject(8, torta, Types.BOOLEAN);
        consulta.setString(9, tema);
        consulta.setObject(10, animacion, Types.BOOLEAN);
        consulta.setString(11, servicio);
    }
}
