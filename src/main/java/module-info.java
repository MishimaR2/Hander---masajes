module com.example.enviosrapidin {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.enviosrapidin to javafx.fxml;
    opens com.example.enviosrapidin.controller to javafx.fxml;
    exports com.example.enviosrapidin;
}