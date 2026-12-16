package org.example.ui;

import org.example.datos.PersistenciaException;
import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.datos.EventoRepository;
import org.example.modelo.*;

public final class Formulario {
    @FXML private TextField codigo, invitados, lugar, horas, rut, nombre, telefono, correo;
    @FXML private ComboBox<Tipo> tipo;
    @FXML private ComboBox<Estado> estado;
    @FXML private ComboBox<Cumpleanos.Tema> tema;
    @FXML private ComboBox<Corporativo.Servicio> servicio;
    @FXML private ComboBox<Cliente> cliente;
    @FXML private DatePicker fecha;
    @FXML private CheckBox torta, animacion, nuevoCliente;
    @FXML private Label titulo, aviso;
    @FXML private Button guardarBtn, cancelarBtn;
    private EventoRepository repo;
    private boolean editar;
    private boolean guardado;

    @FXML private void initialize() {
        guardarBtn.setDefaultButton(true);
        cancelarBtn.setCancelButton(true);
        tipo.getItems().setAll(Tipo.values());
        estado.getItems().setAll(Estado.values());
        tema.getItems().setAll(Cumpleanos.Tema.values());
        servicio.getItems().setAll(Corporativo.Servicio.values());
        tipo.valueProperty().addListener((obs, antes, actual) -> actualizarCamposPorTipo());
        nuevoCliente.selectedProperty().addListener((obs, antes, actual) -> actualizarCamposCliente());
        actualizarCamposPorTipo();
        actualizarCamposCliente();
    }
    private void actualizarCamposPorTipo() {
        Tipo elegido = tipo.getValue();
        horas.setDisable(elegido != Tipo.Matrimonio && elegido != Tipo.Corporativo);
        torta.setDisable(elegido != Tipo.Matrimonio);
        tema.setDisable(elegido != Tipo.Cumpleaños);
        animacion.setDisable(elegido != Tipo.Cumpleaños);
        servicio.setDisable(elegido != Tipo.Corporativo);
        if (elegido != null) {
            codigo.setPromptText(elegido.getPrefijo() + "-0000");
        }
    }
    private void actualizarCamposCliente() {
        boolean registrar = nuevoCliente.isSelected();
        cliente.setDisable(registrar);
        rut.setDisable(!registrar);
        nombre.setDisable(!registrar);
        telefono.setDisable(!registrar);
        correo.setDisable(!registrar);
    }
    public void cargar(EventoRepository repo, Evento e) throws PersistenciaException {
        this.repo = repo;
        editar = e != null;
        cliente.getItems().setAll(repo.listarClientes());
        nuevoCliente.setSelected(cliente.getItems().isEmpty());
        codigo.setEditable(!editar);
        tipo.setDisable(editar);
        estado.setDisable(!editar);
        titulo.setText(editar ? "Editar evento" : "Registrar evento");
        if (!editar) {
            tipo.setValue(Tipo.Matrimonio);
            estado.setValue(Estado.Cotizado);
            fecha.setValue(LocalDate.now());
            return;
        }
        tipo.setValue(e.getTipo());
        codigo.setText(e.getCodigo());
        estado.setValue(e.getEstado());
        fecha.setValue(e.getFecha());
        invitados.setText(Integer.toString(e.getInvitados()));
        lugar.setText(e.getLugar());
        for (Cliente registrado : cliente.getItems()) {
            if (registrado.getRut().equals(e.getCliente().getRut())) {
                cliente.setValue(registrado);
                break;
            }
        }
        if (e instanceof Matrimonio matrimonio) {
            horas.setText(Integer.toString(matrimonio.getHoras()));
            torta.setSelected(matrimonio.isTorta());
        } else if (e instanceof Cumpleanos cumpleanos) {
            tema.setValue(cumpleanos.getTema());
            animacion.setSelected(cumpleanos.isAnimacion());
        } else if (e instanceof Corporativo corporativo) {
            horas.setText(Integer.toString(corporativo.getHoras()));
            servicio.setValue(corporativo.getServicio());
        }
    }
    private int entero(TextField campo, String etiqueta) {
        try { return Integer.parseInt(campo.getText().strip()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(etiqueta + " debe ser un número entero."); }
    }
    @FXML private void guardar() {
        try {
            Evento evento = crearEvento();
            if (editar) {
                repo.actualizar(evento, nuevoCliente.isSelected());
            } else {
                repo.insertar(evento, nuevoCliente.isSelected());
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException ex) {
            aviso.setText(ex.getMessage());
        }
    }
    private Evento crearEvento() {
        Cliente seleccionado = cliente.getValue();
        if (nuevoCliente.isSelected()) {
            seleccionado = new Cliente(rut.getText(), nombre.getText(), telefono.getText(), correo.getText());
        }
        String codigoEvento = codigo.getText().strip();
        LocalDate fechaEvento = fecha.getValue();
        int cantidad = entero(invitados, "La cantidad de invitados");
        String lugarEvento = lugar.getText();
        Estado estadoEvento = estado.getValue();
        Tipo tipoElegido = Validar.obligatorio(tipo.getValue(), "el tipo de evento");
        Evento evento;
        if (tipoElegido == Tipo.Matrimonio) {
            evento = new Matrimonio(codigoEvento, fechaEvento, cantidad, lugarEvento, estadoEvento, seleccionado,
                entero(horas, "La cantidad de horas"), torta.isSelected());
        } else if (tipoElegido == Tipo.Cumpleaños) {
            evento = new Cumpleanos(codigoEvento, fechaEvento, cantidad, lugarEvento, estadoEvento, seleccionado,
                tema.getValue(), animacion.isSelected());
        } else {
            evento = new Corporativo(codigoEvento, fechaEvento, cantidad, lugarEvento, estadoEvento, seleccionado,
                servicio.getValue(), entero(horas, "La cantidad de horas"));
        }
        return evento;
    }

    public boolean fueGuardado() {
        return guardado;
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) codigo.getScene().getWindow();
        ventana.close();
    }
}
