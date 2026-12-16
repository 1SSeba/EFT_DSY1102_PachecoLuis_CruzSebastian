package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.datos.*;
import org.example.ui.Principal;

public final class App extends Application {
    @Override public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("principal.fxml"));
        stage.setScene(new Scene(loader.load(), 950, 550));
        stage.setTitle("Fogón Austral · Eventos de catering");
        stage.show();
        Principal principal = loader.getController();
        principal.conectar(new EventoRepository(new MysqlEventoDao()));
    }

}

