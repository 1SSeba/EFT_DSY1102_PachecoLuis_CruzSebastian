package org.example.ui;

import java.io.IOException;
import org.example.datos.PersistenciaException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.*;
import java.util.List;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import org.example.App;
import org.example.datos.EventoRepository;
import org.example.modelo.*;

public final class Principal {
    @FXML private TableView<Evento> tabla;
    @FXML private TableColumn<Evento,String> codigo, tipo, cliente, fecha, estado, costo, abono;
    @FXML private TextField buscar;
    @FXML private ComboBox<String> filtro;
    @FXML private Label aviso;
    @FXML private Button registrarBtn, editarBtn, eliminarBtn, actualizarBtn;
    private final List<Evento> eventos = new ArrayList<>();
    private final ObservableList<Evento> visibles = FXCollections.observableArrayList();
    private final NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private EventoRepository repo;

    @FXML private void initialize() {
        registrarBtn.setTooltip(new Tooltip("Abrir el formulario de un nuevo evento"));
        actualizarBtn.setTooltip(new Tooltip("Volver a consultar los eventos en la base de datos"));
        codigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        tipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().name()));
        cliente.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCliente().toString()));
        fecha.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getFecha().toString()));
        estado.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEstado().toString()));
        costo.setCellValueFactory(c -> new ReadOnlyStringWrapper(pesos.format(c.getValue().calcularCosto())));
        abono.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue() instanceof ConAbono a ? pesos.format(a.calcularAbono()) : "Al contado"));
        costo.setSortable(false);
        abono.setSortable(false);
        tabla.setItems(visibles);
        filtro.getItems().add("Todos");
        for (Tipo t : Tipo.values()) filtro.getItems().add(t.name());
        filtro.setValue("Todos");
        filtro.valueProperty().addListener((obs, antes, ahora) -> filtrar());
        buscar.textProperty().addListener((obs, antes, ahora) -> filtrar());
        actualizarBotones();
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> actualizarBotones());
    }
    private void actualizarBotones() {
        boolean sinSeleccion = tabla.getSelectionModel().getSelectedItem() == null;
        editarBtn.setDisable(sinSeleccion);
        eliminarBtn.setDisable(sinSeleccion);
    }
    private void filtrar() {
        String texto = buscar.getText().strip().toLowerCase(Locale.ROOT);
        List<Evento> coincidencias = new ArrayList<>();
        for (Evento evento : eventos) {
            String datos = evento.getCodigo() + " " + evento.getCliente();
            boolean coincideTexto = datos.toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideTipo = "Todos".equals(filtro.getValue()) || evento.getTipo().name().equals(filtro.getValue());
            if (coincideTexto && coincideTipo) {
                coincidencias.add(evento);
            }
        }
        visibles.setAll(coincidencias);
        tabla.sort();
    }
    public void conectar(EventoRepository repo) { this.repo = repo; actualizar(); }
    @FXML private void actualizar() {
        try {
            List<Evento> actuales = repo.listarTodos();
            eventos.clear();
            eventos.addAll(actuales);
            filtrar();
            aviso.setText("");
        } catch (PersistenciaException ex) { aviso.setText(ex.getMessage()); }
    }
    @FXML private void registrar() { abrir(null); }
    @FXML private void editar() { abrir(tabla.getSelectionModel().getSelectedItem()); }
    private void abrir(Evento elegido) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("formulario.fxml"));
            Stage modal = new Stage();
            modal.initOwner(tabla.getScene().getWindow());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setTitle(elegido == null ? "Registrar evento" : "Editar evento");
            modal.setScene(new Scene(loader.load(), 540, 650));
            Formulario form = loader.getController();
            form.cargar(repo, elegido);
            modal.showAndWait();
            if (form.fueGuardado()) {
                actualizar();
            }
        } catch (PersistenciaException ex) { aviso.setText(ex.getMessage()); }
          catch (IOException ex) { aviso.setText("Error al abrir el formulario: " + ex.getMessage()); }
    }
    @FXML private void eliminar() {
        Evento e = tabla.getSelectionModel().getSelectedItem();
        if (e == null) return;
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el evento " + e.getCodigo() + "?", ButtonType.CANCEL, ButtonType.YES);
        confirmar.initOwner(tabla.getScene().getWindow());
        if (confirmar.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.YES) return;
        try {
            repo.eliminar(e.getCodigo());
            eventos.remove(e);
            filtrar();
            aviso.setText("");
        } catch (PersistenciaException ex) { aviso.setText(ex.getMessage()); }
          catch (IllegalArgumentException ex) { actualizar(); aviso.setText(ex.getMessage()); }
    }
}
