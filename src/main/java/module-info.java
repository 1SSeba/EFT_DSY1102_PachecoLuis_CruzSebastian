module org.example.fogon {
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;

    exports org.example;
    opens org.example.ui to javafx.fxml;
}
